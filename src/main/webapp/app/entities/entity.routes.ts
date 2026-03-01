import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'fintechWalletApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'wallet',
    data: { pageTitle: 'fintechWalletApp.wallet.home.title' },
    loadChildren: () => import('./wallet/wallet.routes'),
  },
  {
    path: 'transaction-record',
    data: { pageTitle: 'fintechWalletApp.transactionRecord.home.title' },
    loadChildren: () => import('./transaction-record/transaction-record.routes'),
  },
  {
    path: 'transaction-type',
    data: { pageTitle: 'fintechWalletApp.transactionType.home.title' },
    loadChildren: () => import('./transaction-type/transaction-type.routes'),
  },
  {
    path: 'audit-log',
    data: { pageTitle: 'fintechWalletApp.auditLog.home.title' },
    loadChildren: () => import('./audit-log/audit-log.routes'),
  },
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
