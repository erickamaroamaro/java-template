import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';

export interface IWallet {
  id: number;
  accountNumber?: string | null;
  balance?: number | null;
  currency?: string | null;
  createdAt?: dayjs.Dayjs | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewWallet = Omit<IWallet, 'id'> & { id: null };
