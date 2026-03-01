import NavbarItem from 'app/layouts/navbar/navbar-item.model';

export const EntityNavbarItems: NavbarItem[] = [
  {
    name: 'Wallet',
    route: '/wallet',
    translationKey: 'global.menu.entities.wallet',
  },
  {
    name: 'TransactionRecord',
    route: '/transaction-record',
    translationKey: 'global.menu.entities.transactionRecord',
  },
  {
    name: 'TransactionType',
    route: '/transaction-type',
    translationKey: 'global.menu.entities.transactionType',
  },
  {
    name: 'AuditLog',
    route: '/audit-log',
    translationKey: 'global.menu.entities.auditLog',
  },
];
