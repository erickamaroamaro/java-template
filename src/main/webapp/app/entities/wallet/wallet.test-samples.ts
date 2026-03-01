import dayjs from 'dayjs/esm';

import { IWallet, NewWallet } from './wallet.model';

export const sampleWithRequiredData: IWallet = {
  id: 7414,
  accountNumber: 'brood hornet',
  balance: 30502,
  currency: 'eve',
  createdAt: dayjs('2026-03-01T09:14'),
};

export const sampleWithPartialData: IWallet = {
  id: 19694,
  accountNumber: 'longingly chunder',
  balance: 6890.71,
  currency: 'how',
  createdAt: dayjs('2026-03-01T07:54'),
};

export const sampleWithFullData: IWallet = {
  id: 10095,
  accountNumber: 'oof',
  balance: 21889.38,
  currency: 'thr',
  createdAt: dayjs('2026-03-01T13:54'),
};

export const sampleWithNewData: NewWallet = {
  accountNumber: 'unlike',
  balance: 30167.59,
  currency: 'lan',
  createdAt: dayjs('2026-03-01T16:44'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
