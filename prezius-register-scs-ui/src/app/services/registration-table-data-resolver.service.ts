import { Injectable, inject } from '@angular/core';
import { map, Observable, of } from 'rxjs';
import { QdTableDataResolver, QdTableResolvedData, QdTableDataRow } from '@quadrel-enterprise-ui/framework';
import { RegistrationsTableColumnDefinition } from '../components/registrations/registrations.component';
import { GetRegistrationsPageResponseDto, RegistrationService, RegistrationsListItemDto } from '../modules/openapi';

@Injectable()
export class RegistrationsTableDataResolverService implements QdTableDataResolver<RegistrationsTableColumnDefinition> {
  private getRegistrationsUIAPIService = inject(RegistrationService);

  resolve({ filter, page, size, sort }: { filter: any; page: number; size: number; sort: any }): Observable<QdTableResolvedData<RegistrationsTableColumnDefinition>> {
    if (!size) {
      return of({
        data: [],
        page: 0,
        size: 0,
        totalElements: 0,
      });
    }

    return this.getRegistrationsUIAPIService.searchRegistrations(filter, sort, page, size).pipe(
      map((responseDto: GetRegistrationsPageResponseDto) => {
        return {
          data: this.mapResponseDtoListToTableData(responseDto.content!),
          page: responseDto.pageNumber,
          size: responseDto.pageSize,
          totalElements: responseDto.totalElements,
        };
      }),
    );
  }

  private mapResponseDtoListToTableData(responseDtoList: Array<RegistrationsListItemDto>): QdTableDataRow<RegistrationsTableColumnDefinition>[] {
    return responseDtoList.map((item) => this.mapSingleItemToRow(item));
  }

  private mapSingleItemToRow(responseItem: RegistrationsListItemDto): QdTableDataRow<RegistrationsTableColumnDefinition> {
    return {
      id: responseItem.id,
      type: responseItem.type,
      subType: responseItem.subType,
      businessId: responseItem.businessId,
      businessPartnerName: responseItem.businessPartnerName,
      registeredOn: responseItem.registeredOn,
      status: responseItem.status,
    };
  }
}
