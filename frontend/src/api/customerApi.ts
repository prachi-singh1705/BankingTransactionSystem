
export interface Customer {
  customerId: number;
  fullName: string;
  email: string;
  phone: string;
  createdAt: string;
}

export interface Account {
  accountId: number;
  customerId: number;
  accountNumber: string;
  accountType: string;
  balance: number;
  status: string;
  createdAt: string;
}

export interface BankTransaction {
  id: number;
  transactionId: string;
  fromAccountId: number | null;
  toAccountId: number | null;
  transactionType: string;
  amount: number;
  status: string;
  description: string;
  createdAt: string;
}

export interface MoneyTransactionRequest {
  accountId: number;
  amount: string;
  transactionId: string;
}

export interface TransferRequest {
  fromAccountId: number;
  toAccountId: number;
  amount: string;
  transactionId: string;
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let message = `Request failed (${response.status})`;

    try {
      const errorData = await response.json();
      message = errorData.message || errorData.error || message;
    } catch {
      // Keep default error message.
    }

    throw new Error(message);
  }

  return response.json() as Promise<T>;
}

export async function getCustomer(
  customerId: number
): Promise<Customer> {
  const response = await fetch(`/api/customers/${customerId}`);
  return handleResponse<Customer>(response);
}

export async function getCustomerAccounts(
  customerId: number
): Promise<Account[]> {
  const response = await fetch(`/api/accounts/customer/${customerId}`);
  return handleResponse<Account[]>(response);
}

export async function getAccountTransactions(
  accountId: number
): Promise<BankTransaction[]> {
  const response = await fetch(`/api/transactions/account/${accountId}`);
  return handleResponse<BankTransaction[]>(response);
}

export async function depositMoney(
  request: MoneyTransactionRequest
): Promise<BankTransaction> {
  const response = await fetch("/api/transactions/deposit", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  return handleResponse<BankTransaction>(response);
}

export async function withdrawMoney(
  request: MoneyTransactionRequest
): Promise<BankTransaction> {
  const response = await fetch("/api/transactions/withdraw", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  return handleResponse<BankTransaction>(response);
}

export async function transferMoney(
  request: TransferRequest
): Promise<BankTransaction> {
  const response = await fetch("/api/transactions/transfer", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(request),
  });

  return handleResponse<BankTransaction>(response);
}
