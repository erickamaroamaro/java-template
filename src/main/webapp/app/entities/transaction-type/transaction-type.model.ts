export interface ITransactionType {
  id: number;
  name?: string | null;
  code?: string | null;
}

export type NewTransactionType = Omit<ITransactionType, 'id'> & { id: null };
