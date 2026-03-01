import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import TransactionRecordResolve from './route/transaction-record-routing-resolve.service';

const transactionRecordRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/transaction-record.component').then(m => m.TransactionRecordComponent),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/transaction-record-detail.component').then(m => m.TransactionRecordDetailComponent),
    resolve: {
      transactionRecord: TransactionRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/transaction-record-update.component').then(m => m.TransactionRecordUpdateComponent),
    resolve: {
      transactionRecord: TransactionRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/transaction-record-update.component').then(m => m.TransactionRecordUpdateComponent),
    resolve: {
      transactionRecord: TransactionRecordResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default transactionRecordRoute;
