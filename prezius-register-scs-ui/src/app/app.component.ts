import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { ActivatedRoute, NavigationEnd, Router } from '@angular/router';
import {
  QdComment,
  QdCommentsConfig,
  QdCommentsModule,
  QdDialogAuthSessionEndService,
  QdNotificationsModule,
  QdShellConfig,
  QdShellModule,
  QdShellNavigationConfig,
  QdShellServiceNavigationEnvironment,
} from '@quadrel-enterprise-ui/framework';
import { QdAuthenticationService, QdAuthorizationService, QdConfigService } from '@quadrel-enterprise-ui/auth';
import { combineLatest, Observable, Subscription } from 'rxjs';
import { filter, map, startWith, take } from 'rxjs/operators';
import { ServiceUrlsService } from './services/service-urls.service';
import { EXTERNAL_NAVIGATOR } from './services/external-navigator';
import { AsyncPipe } from '@angular/common';
import { ServiceUrlsResponseDto } from './modules/openapi';
import { Store } from '@ngrx/store';
import { AppState } from './store/reducers/app.reducer';
import { FF_PREZIUS_3_0 } from './store/selectors/feature-flags.selector';
import { RegistrationCommentStore, ViewModel } from './store/registration-comment.component.store';
import { RegistrationCommentDto } from './modules/openapi';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss'],
  providers: [RegistrationCommentStore],
  imports: [QdShellModule, QdNotificationsModule, AsyncPipe, QdCommentsModule],
})
export class AppComponent implements OnInit, OnDestroy {
  static readonly SSO_LOGIN_ATTEMPTED_KEY = 'sso_login_attempted';

  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly authenticationService = inject(QdAuthenticationService);
  private readonly authorizationService = inject(QdAuthorizationService);
  private readonly authSupport = inject(QdDialogAuthSessionEndService);
  private readonly configService = inject(QdConfigService);
  private readonly serviceUrlsService = inject(ServiceUrlsService);
  private readonly externalNavigator = inject(EXTERNAL_NAVIGATOR);
  private readonly store = inject<Store<AppState>>(Store);
  private readonly registrationCommentStore = inject(RegistrationCommentStore);

  shellConfig$!: Observable<QdShellConfig>;

  private loginButtonClickHandler?: (event: Event) => void;
  private ssoSessionSubscription?: Subscription;
  private authSuccessSubscription?: Subscription;

  private readonly publicLinks: QdShellNavigationConfig[] = [];

  private readonly matchmakingLinks: QdShellNavigationConfig[] = [
    {
      i18n: 'i18n.navigation.matchmaking',
      handler: (): void => {
        this.serviceUrlsService.getServiceUrls().subscribe(({ preziusBusinessPartnerMatchingBaseUrl }) => this.externalNavigator(preziusBusinessPartnerMatchingBaseUrl));
      },
      icon: 'circleArrow',
    },
  ];

  private setShellConfig(): void {
    this.shellConfig$ = combineLatest([
      this.authenticationService.getClaims().pipe(startWith(null)),
      this.configService.config$,
      this.store.select(FF_PREZIUS_3_0).pipe(startWith(false)),
      this.authorizationService.hasRole({ resource: 'bpmatching' }).pipe(startWith(false)),
    ]).pipe(
      map(([claims, config, isPrezius3_0Enabled, hasBpMatchingRole]) => {
        return {
          title: { i18n: 'i18n.application.title' },
          hasSearch: false,
          isInternal: true,
          serviceNavigation: {
            languageList: ['de', 'fr', 'it', 'en'],
            showLanguages: true,
            showNotifications: true,
            showEportalServices: true,
            showProfile: true,
            pamsAppId: 'APP05778',
            pamsEnvironment: config.pamsEnvironment as QdShellServiceNavigationEnvironment,
            returnUrl: window.location.href,
          },
          isFooterSticky: true,
          copyrightInfo: {
            i18n: 'i18n.application.copyrightInfo',
            showYear: true,
          },
          navigation: isPrezius3_0Enabled
            ? this.createNavigation(claims?.bproles ?? {}, claims?.userroles ?? [])
            : hasBpMatchingRole
              ? [...this.publicLinks, ...this.matchmakingLinks]
              : [...this.publicLinks],
        };
      }),
    );
  }

  readonly registrationId = signal<string | null>(null);
  comments: QdComment[] = [];

  commentsConfig: QdCommentsConfig = {
    addConfig: {
      addButton: {
        i18n: 'i18n.detailview.comments.add',
        disabled: true,
      },
      authorField: {
        value: '',
      },
      confirmDialogHandler: (comment: QdComment): void => {
        this.registrationCommentStore.createComment({ registrationId: this.registrationId(), comment: comment.comment });
      },
    },
  };

  ngOnInit(): void {
    this.setShellConfig();
    this.authenticationService.registerBeforeSessionLogoutHandler(this.authSupport.getLogoutHandler());
    this.setupLoginButtonInterceptor();
    this.setupSsoSessionOAuthFlowTrigger();
    this.setupCommentsSubscriptions();
  }

  ngOnDestroy(): void {
    this.cleanupLoginButtonInterceptor();
    this.cleanupSsoSessionOAuthFlowTrigger();
  }

  /**
   * Intercepts the PAMS service navigation login button to trigger OAuth flow instead.
   *
   * The service navigation web component (ob-service-navigation) is designed for PAMS
   * session authentication and redirects to eportal login page. This doesn't work for
   * OAuth-based applications. This method uses event delegation at the document level
   * to intercept all clicks and check if they target the login button.
   */
  private setupLoginButtonInterceptor(): void {
    // Create a document-level click handler using event delegation
    // This ensures we catch clicks regardless of when the button is created
    this.loginButtonClickHandler = (event: Event): void => {
      const target = event.target as HTMLElement;

      // Check if the clicked element is the login button or inside it
      const loginButton = target.closest('#ob-service-navigation-authentication-link-to-login');

      if (loginButton) {
        event.preventDefault();
        event.stopPropagation();
        event.stopImmediatePropagation();

        this.authenticationService.autoLogin$({ data: {} } as any, { url: this.router.url } as any).subscribe();
      }
    };

    // Add click handler to document with capture phase to intercept early
    document.addEventListener('click', this.loginButtonClickHandler, true);
  }

  /**
   * Cleans up the login button interceptor on component destroy.
   */
  private cleanupLoginButtonInterceptor(): void {
    if (this.loginButtonClickHandler) {
      document.removeEventListener('click', this.loginButtonClickHandler, true);
      this.loginButtonClickHandler = undefined;
    }
  }

  /**
   * Triggers OAuth flow when an SSO session is active but OAuth session is missing.
   *
   * This handles the case where a user has an active eportal/PAMS session (SSO)
   * but doesn't have an OAuth session yet. This typically happens when:
   * 1. Auto-login is disabled (useAutoLogin=false)
   * 2. User has an active SSO session from another application
   * 3. User navigates to this application
   *
   * A sessionStorage guard prevents infinite redirect loops: if we already attempted
   * an SSO-triggered login and returned without successful authentication, we don't
   * try again. The flag is cleared when OIDC authentication succeeds.
   */
  private setupSsoSessionOAuthFlowTrigger(): void {
    this.authSuccessSubscription = this.authenticationService.isAuthenticatedInOidcLib$
      .pipe(
        filter((isAuth) => isAuth),
        take(1),
      )
      .subscribe(() => {
        sessionStorage.removeItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY);
      });

    if (sessionStorage.getItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY)) {
      console.error(
        'SSO login was already attempted but authentication did not succeed. ' +
          'Skipping automatic SSO login to prevent an infinite redirect loop. ' +
          'This may indicate a problem with the OAuth callback processing.',
      );
      return;
    }

    this.ssoSessionSubscription = combineLatest([
      this.configService.config$,
      this.authenticationService.isAuthenticatedInHeaderWidget$,
      this.authenticationService.isAuthenticatedInOidcLib$,
    ])
      .pipe(
        filter(([config, isAuthenticatedInHeaderWidget, isAuthenticatedInOidcLib]) => {
          return !config.useAutoLogin && isAuthenticatedInHeaderWidget && !isAuthenticatedInOidcLib;
        }),
        take(1),
      )
      .subscribe(() => {
        sessionStorage.setItem(AppComponent.SSO_LOGIN_ATTEMPTED_KEY, 'true');
        this.authenticationService.autoLogin$({ data: {} } as any, { url: this.router.url } as any).subscribe();
      });
  }

  private setupCommentsSubscriptions(): void {
    combineLatest([
      this.store.select(FF_PREZIUS_3_0),
      this.authorizationService.hasRole({
        system: 'prezius',
        resource: 'marklicence-registration',
        operation: 'read',
      }),
    ])
      .pipe(map(([enabled, hasRole]) => enabled && hasRole))
      .subscribe((showComments: boolean) => {
        if (showComments) {
          this.setupRegistrationIdTracking();
          this.setupViewModelSubscription();
          this.setupEnableAddButton();
        }
      });
  }

  private setupRegistrationIdTracking(): void {
    this.router.events.pipe(filter((event) => event instanceof NavigationEnd)).subscribe(() => {
      this.processCurrentRoute();
    });
    this.processCurrentRoute();
  }

  private processCurrentRoute(): void {
    const registrationId = this.extractRegistrationId();
    this.registrationId.set(registrationId);

    if (registrationId) {
      this.registrationCommentStore.loadComments(registrationId);
    } else {
      this.comments = [];
    }
  }

  private extractRegistrationId(): string | null {
    let current: ActivatedRoute | null = this.route;

    while (current) {
      const value = current.snapshot.paramMap.get('registrationId');

      if (value) {
        return value;
      }

      current = current.firstChild;
    }

    return null;
  }

  private setupViewModelSubscription(): void {
    this.registrationCommentStore.viewModel$.subscribe((vm: ViewModel) => {
      this.comments = vm.comments.map((dto: RegistrationCommentDto): QdComment => {
        return {
          author: dto.commentBy?.fullName ?? dto.commentBy?.preferredUsername ?? '',
          date: new Date(dto.createdAt),
          comment: dto.comment,
        };
      });
    });
  }

  private setupEnableAddButton(): void {
    this.authorizationService
      .hasRole({
        system: 'prezius',
        resource: 'marklicence-registration',
        operation: 'update',
      })
      .pipe(take(1))
      .subscribe((hasRole: boolean) => {
        if (hasRole) {
          this.commentsConfig.addConfig.addButton.disabled = false;
        }
      });
  }

  /**
   * Cleans up the SSO session OAuth flow trigger on component destroy.
   */
  private cleanupSsoSessionOAuthFlowTrigger(): void {
    if (this.ssoSessionSubscription) {
      this.ssoSessionSubscription.unsubscribe();
      this.ssoSessionSubscription = undefined;
    }
    if (this.authSuccessSubscription) {
      this.authSuccessSubscription.unsubscribe();
      this.authSuccessSubscription = undefined;
    }
  }

  private createNavigation(bpRoles: { [bpId: string]: string[] }, userroles: string[]): QdShellNavigationConfig[] {
    const isGP = Object.keys(bpRoles).length > 0;
    const isEMK = userroles.length > 0;
    const allRoles = [...userroles, ...Object.values(bpRoles).flat()];
    const hasRole = (role: string): boolean => allRoles.some((r) => r.includes(role));

    const entries: Array<[boolean, QdShellNavigationConfig]> = [
      [
        true,
        {
          i18n: 'i18n.navigation.preziusInfo',
          icon: 'circleInfo',
          handler: () => {
            this.router.navigate(['registrations']);
          },
          isCurrent: true,
        },
      ],
      [
        hasRole('marklicence-application') || hasRole('agreement-application') || hasRole('application'),
        { i18n: 'i18n.navigation.application', icon: 'licenseDraft', handler: this.serviceUrlHandler('preziusApplicationBaseUrl') },
      ],
      [isEMK && hasRole('bpmatching'), { i18n: 'i18n.navigation.matchmaking', icon: 'circleArrow', handler: this.serviceUrlHandler('preziusBusinessPartnerMatchingBaseUrl') }],
      [(isGP || isEMK) && hasRole('billing'), { i18n: 'i18n.navigation.invoices', icon: 'fileText', handler: this.serviceUrlHandler('preziusBillingServiceBaseUrl') }],
      [isEMK && hasRole('reporting'), { i18n: 'i18n.navigation.reporting', icon: 'analytics', handler: this.serviceUrlHandler('preziusReportingServiceBaseUrl') }],
      [(isGP || isEMK) && hasRole('order'), { i18n: 'i18n.navigation.orders', icon: 'cube', handler: this.serviceUrlHandler('preziusOrderServiceBaseUrl') }],
      [isEMK && hasRole('analysis'), { i18n: 'i18n.navigation.protocols', icon: 'task', handler: this.serviceUrlHandler('preziusAnalysisServiceBaseUrl') }],
      [hasRole('auditcase'), { i18n: 'i18n.navigation.audit', icon: 'eye', handler: this.serviceUrlHandler('preziusAuditServiceBaseUrl') }],
    ];

    return entries.filter(([visible]) => visible).map(([, item]) => item);
  }

  private serviceUrlHandler(urlKey: keyof ServiceUrlsResponseDto): () => void {
    return (): void => {
      this.serviceUrlsService.getServiceUrls().subscribe((urls) => this.externalNavigator(urls[urlKey]));
    };
  }
}
