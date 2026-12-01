import { Observable } from 'rxjs';
import { Injectable, inject } from '@angular/core';
import { ServiceUrlsResponseDto, UrlsService } from '../modules/openapi';

@Injectable({
  providedIn: 'root',
})
export class ServiceUrlsService {
  private readonly urlsApi = inject(UrlsService);

  getServiceUrls(): Observable<ServiceUrlsResponseDto> {
    return this.urlsApi.getServiceUrls();
  }
}
