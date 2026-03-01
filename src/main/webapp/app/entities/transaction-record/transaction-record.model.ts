import dayjs from 'dayjs/esm';
import { IWallet } from 'app/entities/wallet/wallet.model';
import { ITransactionType } from 'app/entities/transaction-type/transaction-type.model';
import { TransactionStatus } from 'app/entities/enumerations/transaction-status.model';

export interface ITransactionRecord {
  id: number;
  transactionId?: string | null;
  amount?: number | null;
  description?: string | null;
  status?: keyof typeof TransactionStatus | null;
  timestamp?: dayjs.Dayjs | null;
  wallet?: Pick<IWallet, 'id' | 'accountNumber'> | null;
  type?: Pick<ITransactionType, 'id' | 'name'> | null;
}

export type NewTransactionRecord = Omit<ITransactionRecord, 'id'> & { id: null };
