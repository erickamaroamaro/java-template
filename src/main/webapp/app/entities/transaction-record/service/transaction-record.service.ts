import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable, map } from 'rxjs';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ITransactionRecord, NewTransactionRecord } from '../transaction-record.model';

export type PartialUpdateTransactionRecord = Partial<ITransactionRecord> & Pick<ITransactionRecord, 'id'>;

type RestOf<T extends ITransactionRecord | NewTransactionRecord> = Omit<T, 'timestamp'> & {
  timestamp?: string | null;
};

export type RestTransactionRecord = RestOf<ITransactionRecord>;

export type NewRestTransactionRecord = RestOf<NewTransactionRecord>;

export type PartialUpdateRestTransactionRecord = RestOf<PartialUpdateTransactionRecord>;

export type EntityResponseType = HttpResponse<ITransactionRecord>;
export type EntityArrayResponseType = HttpResponse<ITransactionRecord[]>;

@Injectable({ providedIn: 'root' })
export class TransactionRecordService {
  protected readonly http = inject(HttpClient);
  protected readonly applicationConfigService = inject(ApplicationConfigService);

  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/transaction-records');

  create(transactionRecord: NewTransactionRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transactionRecord);
    return this.http
      .post<RestTransactionRecord>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(transactionRecord: ITransactionRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transactionRecord);
    return this.http
      .put<RestTransactionRecord>(`${this.resourceUrl}/${this.getTransactionRecordIdentifier(transactionRecord)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(transactionRecord: PartialUpdateTransactionRecord): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(transactionRecord);
    return this.http
      .patch<RestTransactionRecord>(`${this.resourceUrl}/${this.getTransactionRecordIdentifier(transactionRecord)}`, copy, {
        observe: 'response',
      })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestTransactionRecord>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestTransactionRecord[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getTransactionRecordIdentifier(transactionRecord: Pick<ITransactionRecord, 'id'>): number {
    return transactionRecord.id;
  }

  compareTransactionRecord(o1: Pick<ITransactionRecord, 'id'> | null, o2: Pick<ITransactionRecord, 'id'> | null): boolean {
    return o1 && o2 ? this.getTransactionRecordIdentifier(o1) === this.getTransactionRecordIdentifier(o2) : o1 === o2;
  }

  addTransactionRecordToCollectionIfMissing<Type extends Pick<ITransactionRecord, 'id'>>(
    transactionRecordCollection: Type[],
    ...transactionRecordsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const transactionRecords: Type[] = transactionRecordsToCheck.filter(isPresent);
    if (transactionRecords.length > 0) {
      const transactionRecordCollectionIdentifiers = transactionRecordCollection.map(transactionRecordItem =>
        this.getTransactionRecordIdentifier(transactionRecordItem),
      );
      const transactionRecordsToAdd = transactionRecords.filter(transactionRecordItem => {
        const transactionRecordIdentifier = this.getTransactionRecordIdentifier(transactionRecordItem);
        if (transactionRecordCollectionIdentifiers.includes(transactionRecordIdentifier)) {
          return false;
        }
        transactionRecordCollectionIdentifiers.push(transactionRecordIdentifier);
        return true;
      });
      return [...transactionRecordsToAdd, ...transactionRecordCollection];
    }
    return transactionRecordCollection;
  }

  protected convertDateFromClient<T extends ITransactionRecord | NewTransactionRecord | PartialUpdateTransactionRecord>(
    transactionRecord: T,
  ): RestOf<T> {
    return {
      ...transactionRecord,
      timestamp: transactionRecord.timestamp?.toJSON() ?? null,
    };
  }

  protected convertDateFromServer(restTransactionRecord: RestTransactionRecord): ITransactionRecord {
    return {
      ...restTransactionRecord,
      timestamp: restTransactionRecord.timestamp ? dayjs(restTransactionRecord.timestamp) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestTransactionRecord>): HttpResponse<ITransactionRecord> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestTransactionRecord[]>): HttpResponse<ITransactionRecord[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
