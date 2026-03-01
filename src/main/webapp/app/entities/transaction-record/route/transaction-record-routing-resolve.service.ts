import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { EMPTY, Observable, of } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ITransactionRecord } from '../transaction-record.model';
import { TransactionRecordService } from '../service/transaction-record.service';

const transactionRecordResolve = (route: ActivatedRouteSnapshot): Observable<null | ITransactionRecord> => {
  const id = route.params.id;
  if (id) {
    return inject(TransactionRecordService)
      .find(id)
      .pipe(
        mergeMap((transactionRecord: HttpResponse<ITransactionRecord>) => {
          if (transactionRecord.body) {
            return of(transactionRecord.body);
          }
          inject(Router).navigate(['404']);
          return EMPTY;
        }),
      );
  }
  return of(null);
};

export default transactionRecordResolve;
