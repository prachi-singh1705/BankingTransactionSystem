
import { motion } from "framer-motion";
import {
  ArrowDownLeft,
  ArrowLeftRight,
  ArrowUpRight,
  Bell,
  ChevronDown,
  CircleHelp,
  CreditCard,
  Download,
  Eye,
  EyeOff,
  LayoutDashboard,
  LogOut,
  MoreHorizontal,
  Plus,
  Search,
  Settings,
  ShieldCheck,
  Sparkles,
  Wallet,
  Zap,
} from "lucide-react";
import { useEffect, useState } from "react";
import {
  getCustomer,
  getCustomerAccounts,
  getAccountTransactions,
  depositMoney,
  withdrawMoney,
  transferMoney,
} from "./api/customerApi";
import type {
  Customer,
  Account,
  BankTransaction,
} from "./api/customerApi";
import "./App.css";

const rise = {
  hidden: { opacity: 0, y: 24 },
  visible: { opacity: 1, y: 0 },
};

function formatCurrency(amount: number) {
  return `₹${Math.abs(amount).toLocaleString("en-IN", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })}`;
}

function formatDate(date: string) {
  return new Date(date).toLocaleString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

function getTransactionDirection(
  transaction: BankTransaction,
  accountId: number
) {
  if (transaction.toAccountId === accountId) return "income";
  if (transaction.fromAccountId === accountId) return "expense";
  return "neutral";
}

function getTransactionInitials(type: string) {
  switch (type.toUpperCase()) {
    case "DEPOSIT":
      return "DP";
    case "WITHDRAWAL":
      return "WD";
    case "TRANSFER":
      return "TR";
    default:
      return "TX";
  }
}

type TransactionAction = "DEPOSIT" | "WITHDRAWAL" | "TRANSFER";

function App() {
  const [balanceVisible, setBalanceVisible] = useState(true);
  const [activeNav, setActiveNav] = useState("Overview");

  const [activeAction, setActiveAction] =
    useState<TransactionAction | null>(null);

  const [transactionAmount, setTransactionAmount] = useState("");
  const [recipientAccountId, setRecipientAccountId] = useState("");
  const [transactionLoading, setTransactionLoading] = useState(false);
  const [transactionMessage, setTransactionMessage] = useState("");
  const [transactionError, setTransactionError] = useState("");

  const [customer, setCustomer] = useState<Customer | null>(null);
  const [account, setAccount] = useState<Account | null>(null);
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [selectedAccount, setSelectedAccount] = useState<Account | null>(null);
  const [transactions, setTransactions] = useState<BankTransaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [apiError, setApiError] = useState("");

  useEffect(() => {
    async function loadDashboard() {
      try {
        setLoading(true);
        setApiError("");

        const [customerData, accountsData] = await Promise.all([
          getCustomer(1),
          getCustomerAccounts(1),
        ]);

        const primaryAccount = accountsData.find(
          (item) => item.accountId === 1
        );
        if (!primaryAccount) {
          throw new Error("Primary account not found.");
        }

        const transactionData = await getAccountTransactions(
          primaryAccount.accountId
        );

    setCustomer(customerData);
    setAccounts(accountsData);
    setAccount(primaryAccount);
    setSelectedAccount(primaryAccount);
    setTransactions(transactionData);
      } catch (error) {
        setApiError(
          error instanceof Error
            ? error.message
            : "Unable to load dashboard data."
        );
      } finally {
        setLoading(false);
      }
    }

    loadDashboard();
  }, []);

  const navItems = [
    { label: "Overview", icon: LayoutDashboard },
    { label: "My accounts", icon: Wallet },
    { label: "Transactions", icon: ArrowLeftRight },
    { label: "My cards", icon: CreditCard },
  ];

  const customerInitials = customer?.fullName
    ? customer.fullName
        .split(" ")
        .map((part) => part[0])
        .join("")
        .slice(0, 2)
        .toUpperCase()
    : "CU";

  const formattedBalance = account
    ? formatCurrency(account.balance)
    : "₹0.00";

  const successfulTransactions = transactions.filter(
    (transaction) => transaction.status.toUpperCase() === "SUCCESS"
  );

  const totalIncome = account
    ? successfulTransactions
        .filter((transaction) => transaction.toAccountId === account.accountId)
        .reduce((total, transaction) => total + transaction.amount, 0)
    : 0;

  const totalExpenses = account
    ? successfulTransactions
        .filter((transaction) => transaction.fromAccountId === account.accountId)
        .reduce((total, transaction) => total + transaction.amount, 0)
    : 0;

  const currentMonth = new Intl.DateTimeFormat("en-IN", {
    month: "2-digit",
    timeZone: "Asia/Kolkata",
  }).format(new Date());

  const currentYear = new Intl.DateTimeFormat("en-IN", {
    year: "numeric",
    timeZone: "Asia/Kolkata",
  }).format(new Date());

  const currentMonthTransactions = successfulTransactions.filter(
    (transaction) => {
      const date = new Date(transaction.createdAt);

      const month = new Intl.DateTimeFormat("en-IN", {
        month: "2-digit",
        timeZone: "Asia/Kolkata",
      }).format(date);

      const year = new Intl.DateTimeFormat("en-IN", {
        year: "numeric",
        timeZone: "Asia/Kolkata",
      }).format(date);

      return month === currentMonth && year === currentYear;
    }
  );

  const monthlyIncome = account
    ? currentMonthTransactions
        .filter((transaction) => transaction.toAccountId === account.accountId)
        .reduce((total, transaction) => total + transaction.amount, 0)
    : 0;

  const monthlyExpenses = account
    ? currentMonthTransactions
        .filter((transaction) => transaction.fromAccountId === account.accountId)
        .reduce((total, transaction) => total + transaction.amount, 0)
    : 0;

  const monthlyAnalytics = Array.from({ length: 6 }, (_, index) => {
    const date = new Date();
    date.setDate(1);
    date.setMonth(date.getMonth() - (5 - index));

    const month = new Intl.DateTimeFormat("en-IN", {
      month: "2-digit",
      timeZone: "Asia/Kolkata",
    }).format(date);

    const year = new Intl.DateTimeFormat("en-IN", {
      year: "numeric",
      timeZone: "Asia/Kolkata",
    }).format(date);

    const monthTransactions = successfulTransactions.filter(
      (transaction) => {
        const transactionDate = new Date(transaction.createdAt);

        const transactionMonth = new Intl.DateTimeFormat("en-IN", {
          month: "2-digit",
          timeZone: "Asia/Kolkata",
        }).format(transactionDate);

        const transactionYear = new Intl.DateTimeFormat("en-IN", {
          year: "numeric",
          timeZone: "Asia/Kolkata",
        }).format(transactionDate);

        return transactionMonth === month && transactionYear === year;
      }
    );

    const income = account
      ? monthTransactions
          .filter((transaction) => transaction.toAccountId === account.accountId)
          .reduce((total, transaction) => total + transaction.amount, 0)
      : 0;

    const expenses = account
      ? monthTransactions
          .filter((transaction) => transaction.fromAccountId === account.accountId)
          .reduce((total, transaction) => total + transaction.amount, 0)
      : 0;

    return {
      label: new Intl.DateTimeFormat("en-IN", {
        month: "short",
        timeZone: "Asia/Kolkata",
      }).format(date),
      income,
      expenses,
    };
  });

  const chartMaximum = Math.max(
    1,
    ...monthlyAnalytics.flatMap((item) => [item.income, item.expenses])
  );

  const handleTransaction = async () => {
    if (!account || !activeAction) return;

    setTransactionMessage("");
    setTransactionError("");

    const amount = transactionAmount.trim();

    if (
      !amount ||
      !/^\d+(\.\d{1,2})?$/.test(amount) ||
      Number(amount) <= 0
    ) {
      setTransactionError(
        "Please enter a valid amount (up to 2 decimal places)."
      );
      return;
    }

    if (
      activeAction === "TRANSFER" &&
      (!recipientAccountId.trim() ||
        !/^\d+$/.test(recipientAccountId) ||
        Number(recipientAccountId) === account.accountId)
    ) {
      setTransactionError("Please enter a valid recipient account ID.");
      return;
    }

    setTransactionLoading(true);

    try {
      const transactionId = crypto.randomUUID();

      if (activeAction === "DEPOSIT") {
        await depositMoney({
          accountId: account.accountId,
          amount,
          transactionId,
        });
      } else if (activeAction === "WITHDRAWAL") {
        await withdrawMoney({
          accountId: account.accountId,
          amount,
          transactionId,
        });
      } else {
        await transferMoney({
          fromAccountId: account.accountId,
          toAccountId: Number(recipientAccountId),
          amount,
          transactionId,
        });
      }

      const updatedAccounts = await getCustomerAccounts(account.customerId);
      setAccounts(updatedAccounts);

      const updatedAccount = updatedAccounts.find(
        (item) => item.accountId === account.accountId
      );

      if (updatedAccount) {
        setAccount(updatedAccount);
        setSelectedAccount((current) =>
          current?.accountId === updatedAccount.accountId
            ? updatedAccount
            : current
        );
      }

      const updatedTransactions = await getAccountTransactions(
        account.accountId
      );

      setTransactions(updatedTransactions);

      setTransactionMessage("Transaction completed successfully.");
      setTransactionAmount("");
      setRecipientAccountId("");
      setActiveAction(null);
    } catch (error) {
      setTransactionError(
        error instanceof Error ? error.message : "Transaction failed."
      );
    } finally {
      setTransactionLoading(false);
    }
  };

  return (
    <div className="credo-app">
      <div className="ambient ambient-one" />
      <div className="ambient ambient-two" />

      <aside className="credo-sidebar">
        <motion.div
          className="credo-brand"
          initial={{ opacity: 0, x: -20 }}
          animate={{ opacity: 1, x: 0 }}
        >
          <div className="brand-symbol">
            <Sparkles size={22} />
          </div>
          <div>
            <strong>
              CREDO<span>.</span>
            </strong>
            <small>YOUR FINANCIAL WORLD</small>
          </div>
        </motion.div>

        <div className="sidebar-caption">MAIN MENU</div>

        <nav className="credo-nav">
          {navItems.map(({ label, icon: Icon }) => (
            <button
              key={label}
              className={`credo-nav-link ${
                activeNav === label ? "selected" : ""
              }`}
              onClick={() => setActiveNav(label)}
            >
              <Icon size={19} />
              <span>{label}</span>
              {activeNav === label && <motion.i layoutId="nav-indicator" />}
            </button>
          ))}
        </nav>

        <div className="sidebar-caption preferences-caption">
          PREFERENCES
        </div>

        <nav className="credo-nav">
          <button className="credo-nav-link">
            <ShieldCheck size={19} />
            <span>Security</span>
          </button>
          <button className="credo-nav-link">
            <Settings size={19} />
            <span>Settings</span>
          </button>
          <button className="credo-nav-link">
            <CircleHelp size={19} />
            <span>Help centre</span>
          </button>
        </nav>

        <div className="sidebar-spacer" />

        <motion.div className="sidebar-support" whileHover={{ y: -4 }}>
          <div className="support-glow">
            <ShieldCheck size={23} />
          </div>
          <strong>Your security matters.</strong>
          <p>Your financial world is protected with care.</p>
          <button>
            Explore security <span>↗</span>
          </button>
        </motion.div>

        <div className="sidebar-profile">
          <div className="profile-avatar">{customerInitials}</div>
          <div className="profile-details">
            <strong>{customer?.fullName ?? "Loading customer..."}</strong>
            <small>Personal account</small>
          </div>
          <button aria-label="Log out">
            <LogOut size={17} />
          </button>
        </div>
      </aside>

      <main className="credo-main">
        <header className="credo-topbar">
          <div className="topbar-path">
            Workspace <span>/</span> <strong>{activeNav}</strong>
          </div>

          <div className="topbar-actions">
            <button className="top-icon" aria-label="Search">
              <Search size={19} />
            </button>

            <button
              className="top-icon notification-icon"
              aria-label="Notifications"
            >
              <Bell size={19} />
              <i />
            </button>

            <div className="top-user">
              <div className="profile-avatar small-avatar">
                {customerInitials}
              </div>
              <ChevronDown size={15} />
            </div>
          </div>
        </header>

        <div className="credo-content">
          {activeNav === "My accounts" && (
  <motion.section
    className="quick-section"
    initial={{ opacity: 0, y: 18 }}
    animate={{ opacity: 1, y: 0 }}
    transition={{ duration: 0.4 }}
    style={{ paddingTop: "30px" }}
  >
    <div className="section-title-row">
      <div>
        <div className="section-kicker">YOUR FINANCIAL PORTFOLIO</div>
        <h3>My Accounts</h3>
        <p>Manage and view all your connected bank accounts.</p>
      </div>
    </div>

    <div
      className="quick-grid"
      style={{
        gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))",
        marginBottom: "28px",
      }}
    >
      <div className="metric-card">
        <div className="metric-top">
          <div className="metric-icon income-metric">
            <Wallet size={19} />
          </div>
          <span>TOTAL ACCOUNTS</span>
        </div>
        <strong>{loading ? "..." : accounts.length}</strong>
        <small className="metric-positive">Accounts linked to your profile</small>
      </div>

      <div className="metric-card">
        <div className="metric-top">
          <div className="metric-icon income-metric">
            <ArrowDownLeft size={19} />
          </div>
          <span>COMBINED BALANCE</span>
        </div>
        <strong>
          {loading
            ? "Loading..."
            : balanceVisible
              ? formatCurrency(
                  accounts.reduce((sum, item) => sum + item.balance, 0)
                )
              : "₹ •••••••"}
        </strong>
        <small className="metric-positive">Total balance across all accounts</small>
      </div>
    </div>

    {apiError && (
      <div className="api-error" role="alert">
        Unable to load accounts: {apiError}
      </div>
    )}

    {loading ? (
      <div className="metric-card">Loading your accounts...</div>
    ) : accounts.length === 0 ? (
      <div className="metric-card">
        <h3>No accounts found</h3>
        <p>Your bank accounts will appear here when available.</p>
      </div>
    ) : (
      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fit, minmax(260px, 1fr))",
          gap: "18px",
          marginBottom: "28px",
        }}
      >
        {accounts.map((item) => (
          <motion.button
            key={item.accountId}
            type="button"
            onClick={() => setSelectedAccount(item)}
            whileHover={{ y: -5 }}
            whileTap={{ scale: 0.99 }}
            style={{
              textAlign: "left",
              padding: "22px",
              borderRadius: "16px",
              cursor: "pointer",
              color: "#fff",
              background:
                selectedAccount?.accountId === item.accountId
                  ? "linear-gradient(135deg, #742027, #241113)"
                  : "linear-gradient(135deg, #211a1a, #111010)",
              border:
                selectedAccount?.accountId === item.accountId
                  ? "1px solid rgba(233,185,73,0.65)"
                  : "1px solid rgba(255,255,255,0.09)",
              boxShadow:
                selectedAccount?.accountId === item.accountId
                  ? "0 10px 30px rgba(120,30,35,0.18)"
                  : "none",
            }}
          >
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                marginBottom: "24px",
              }}
            >
              <Wallet size={23} color="#e9b949" />
              <span
                style={{
                  fontSize: "11px",
                  color: item.status === "ACTIVE" ? "#63d9a0" : "#ff829c",
                  letterSpacing: "1px",
                }}
              >
                {item.status}
              </span>
            </div>

            <small style={{ color: "#b8aa99" }}>
              {item.accountType} ACCOUNT
            </small>

            <h3 style={{ margin: "10px 0", letterSpacing: "2px" }}>
              •••• {item.accountNumber.slice(-4)}
            </h3>

            <div style={{ color: "#b8aa99", fontSize: "12px" }}>
              Account ID: {item.accountId}
            </div>

            <div style={{ marginTop: "22px" }}>
              <small style={{ color: "#b8aa99" }}>AVAILABLE BALANCE</small>
              <h3 style={{ marginTop: "6px", color: "#e9b949" }}>
                {balanceVisible
                  ? formatCurrency(item.balance)
                  : "₹ •••••••"}
              </h3>
            </div>

            <div
              style={{
                marginTop: "18px",
                fontSize: "12px",
                color: "#e9b949",
              }}
            >
              {selectedAccount?.accountId === item.accountId
                ? "Selected account ✓"
                : "View account details →"}
            </div>
          </motion.button>
        ))}
      </div>
    )}

    {selectedAccount && (
      <div
        className="metric-card"
        style={{ padding: "26px", marginBottom: "24px" }}
      >
        <div className="section-kicker">ACCOUNT INFORMATION</div>
        <h3 style={{ margin: "10px 0 22px", color: "#fff" }}>
          Selected Account Details
        </h3>

        <div
          style={{
            display: "grid",
            gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))",
            gap: "22px",
          }}
        >
          <div>
            <small style={{ color: "#a99a8c" }}>ACCOUNT HOLDER</small>
            <p style={{ color: "#fff", marginTop: "8px" }}>
              {customer?.fullName ?? "—"}
            </p>
          </div>

          <div>
            <small style={{ color: "#a99a8c" }}>ACCOUNT NUMBER</small>
            <p style={{ color: "#fff", marginTop: "8px" }}>
              {selectedAccount.accountNumber}
            </p>
          </div>

          <div>
            <small style={{ color: "#a99a8c" }}>ACCOUNT TYPE</small>
            <p style={{ color: "#fff", marginTop: "8px" }}>
              {selectedAccount.accountType}
            </p>
          </div>

          <div>
            <small style={{ color: "#a99a8c" }}>ACCOUNT STATUS</small>
            <p
              style={{
                color:
                  selectedAccount.status === "ACTIVE" ? "#63d9a0" : "#ff829c",
                marginTop: "8px",
              }}
            >
              {selectedAccount.status}
            </p>
          </div>

          <div>
            <small style={{ color: "#a99a8c" }}>ACCOUNT CREATED</small>
            <p style={{ color: "#fff", marginTop: "8px" }}>
              {formatDate(selectedAccount.createdAt)}
            </p>
          </div>

          <div>
            <small style={{ color: "#a99a8c" }}>CURRENT BALANCE</small>
            <p style={{ color: "#e9b949", marginTop: "8px", fontWeight: 700 }}>
              {balanceVisible
                ? formatCurrency(selectedAccount.balance)
                : "₹ •••••••"}
            </p>
          </div>
        </div>
      </div>
    )}
  </motion.section>
)}
          {activeNav !== "My accounts" && (
            <>
          <motion.section
            className="cinematic-hero"
            initial="hidden"
            animate="visible"
            variants={{
              hidden: {},
              visible: {
                transition: { staggerChildren: 0.13 },
              },
            }}
          >
            <div className="hero-grid" />
            <div className="hero-orb hero-orb-one" />
            <div className="hero-orb hero-orb-two" />

            <div className="hero-copy">
              <motion.div className="hero-eyebrow" variants={rise}>
                <Sparkles size={14} /> YOUR MONEY. YOUR MOMENT.
              </motion.div>

              <motion.h1 variants={rise}>
                Banking, <br />
                <span>beyond</span> ordinary
                <span className="hero-period">.</span>
              </motion.h1>

              <motion.p variants={rise}>
                A smarter way to experience your financial world.
                Welcome to a new perspective on banking.
              </motion.p>

              <motion.div className="hero-actions" variants={rise}>
                <button
                  className="hero-primary"
                  onClick={() => setActiveNav("My accounts")}
                >
                  Explore accounts <ArrowDownLeft size={17} />
                </button>

                <span className="hero-trust">
                  <ShieldCheck size={15} /> Secure banking experience
                </span>
              </motion.div>
            </div>
  
            <motion.div
              className="hero-card-scene"
              initial={{ opacity: 0, scale: 0.72, rotate: -12, x: 50 }}
              animate={{ opacity: 1, scale: 1, rotate: 0, x: 0 }}
              transition={{
                duration: 1,
                delay: 0.3,
                type: "spring",
                stiffness: 75,
              }}
            >
              <motion.div
                className="floating-card"
                animate={{ y: [0, -13, 0], rotateZ: [-1, 1, -1] }}
                transition={{
                  duration: 5,
                  repeat: Infinity,
                  ease: "easeInOut",
                }}
              >
                <div className="bank-card-shine" />

                <div className="bank-card-top">
                  <span>
                    CREDO<span className="card-dot">.</span>
                  </span>
                  <span className="card-chip">◈</span>
                </div>

                <div className="card-chip-art">
                  <div />
                  <div />
                  <div />
                  <div />
                </div>

                <div className="card-number">
                  •••• &nbsp; •••• &nbsp; •••• &nbsp;
                  {account ? account.accountNumber.slice(-4) : "••••"}
                </div>

                <div className="bank-card-bottom">
                  <div>
                    <small>ACCOUNT HOLDER</small>
                    <strong>{customer?.fullName ?? "YOUR NAME"}</strong>
                  </div>
                  <div className="card-network">◉</div>
                </div>
              </motion.div>

              <motion.div
                className="orbit orbit-one"
                animate={{ rotate: 360 }}
                transition={{
                  duration: 24,
                  repeat: Infinity,
                  ease: "linear",
                }}
              />

              <motion.div
                className="orbit orbit-two"
                animate={{ rotate: -360 }}
                transition={{
                  duration: 32,
                  repeat: Infinity,
                  ease: "linear",
                }}
              />

              <motion.div
                className="hero-floating-tag tag-top"
                animate={{ y: [0, -7, 0] }}
                transition={{ duration: 3, repeat: Infinity }}
              >
                <Zap size={14} /> Smart banking
              </motion.div>

              <motion.div
                className="hero-floating-tag tag-bottom"
                animate={{ y: [0, 7, 0] }}
                transition={{ duration: 4, repeat: Infinity }}
              >
                <ShieldCheck size={14} /> Protected
              </motion.div>
            </motion.div>

            <div className="hero-bottom-label">
              <span /> CREDO FINANCIAL EXPERIENCE <span>01 / 04</span>
            </div>
          </motion.section>

          <motion.section
            className="dashboard-heading"
            initial="hidden"
            animate="visible"
            variants={{
              visible: { transition: { staggerChildren: 0.12 } },
            }}
          >
            <motion.div variants={rise}>
              <div className="section-kicker">
                YOUR PERSONAL BANKING SPACE
              </div>

              <h2>
                Welcome, {customer?.fullName ?? "Customer"} <span>✦</span>
              </h2>

              <p>Here's your financial overview at a glance.</p>
            </motion.div>

            <motion.button className="download-button" variants={rise}>
              <Download size={16} /> Download statement
            </motion.button>
          </motion.section>

          {apiError && (
            <div className="api-error" role="alert">
              Dashboard data could not be loaded: {apiError}
            </div>
          )}

          {transactionMessage && (
            <div
              role="status"
              style={{
                marginBottom: "18px",
                padding: "13px 16px",
                borderRadius: "10px",
                background: "rgba(53,199,122,0.10)",
                border: "1px solid rgba(53,199,122,0.28)",
                color: "#63d9a0",
                fontSize: "14px",
              }}
            >
              {transactionMessage}
            </div>
          )}

          {activeAction && (
            <div
              onClick={() => {
                if (!transactionLoading) setActiveAction(null);
              }}
              style={{
                position: "fixed",
                inset: 0,
                zIndex: 1000,
                background: "rgba(0,0,0,0.78)",
                backdropFilter: "blur(8px)",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                padding: "20px",
              }}
            >
              <div
                onClick={(event) => event.stopPropagation()}
                style={{
                  width: "100%",
                  maxWidth: "440px",
                  padding: "30px",
                  borderRadius: "20px",
                  background: "#171313",
                  border: "1px solid rgba(233,185,73,0.25)",
                  boxShadow: "0 25px 80px rgba(0,0,0,0.6)",
                }}
              >
                <div
                  style={{
                    display: "flex",
                    justifyContent: "space-between",
                    alignItems: "center",
                    marginBottom: "24px",
                  }}
                >
                  <div>
                    <div className="section-kicker">
                      CREDO TRANSACTIONS
                    </div>
                    <h3 style={{ color: "#fff", marginTop: "8px" }}>
                      {activeAction === "DEPOSIT"
                        ? "Deposit Money"
                        : activeAction === "WITHDRAWAL"
                          ? "Withdraw Money"
                          : "Transfer Money"}
                    </h3>
                  </div>

                  <button
                    onClick={() => setActiveAction(null)}
                    disabled={transactionLoading}
                    style={{
                      background: "transparent",
                      color: "#fff",
                      border: "none",
                      fontSize: "24px",
                      cursor: "pointer",
                    }}
                  >
                    ×
                  </button>
                </div>

                <p
                  style={{
                    color: "#aaa",
                    fontSize: "13px",
                    marginBottom: "20px",
                  }}
                >
                  Account: {account?.accountNumber ?? "Loading..."}
                </p>

                <label style={{ color: "#ddd", fontSize: "13px" }}>
                  Amount (₹)
                </label>

                <input
                  type="number"
                  min="0.01"
                  step="0.01"
                  placeholder="Enter amount"
                  value={transactionAmount}
                  onChange={(event) =>
                    setTransactionAmount(event.target.value)
                  }
                  disabled={transactionLoading}
                  style={{
                    width: "100%",
                    boxSizing: "border-box",
                    padding: "14px",
                    marginTop: "8px",
                    marginBottom: "20px",
                    borderRadius: "10px",
                    border: "1px solid rgba(233,185,73,0.25)",
                    background: "#0c0b0b",
                    color: "#fff",
                    fontSize: "16px",
                    outline: "none",
                  }}
                />

                {activeAction === "TRANSFER" && (
                  <>
                    <label style={{ color: "#ddd", fontSize: "13px" }}>
                      Recipient Account ID
                    </label>

                    <input
                      type="number"
                      min="1"
                      step="1"
                      placeholder="Enter recipient account ID"
                      value={recipientAccountId}
                      onChange={(event) =>
                        setRecipientAccountId(event.target.value)
                      }
                      disabled={transactionLoading}
                      style={{
                        width: "100%",
                        boxSizing: "border-box",
                        padding: "14px",
                        marginTop: "8px",
                        marginBottom: "20px",
                        borderRadius: "10px",
                        border: "1px solid rgba(233,185,73,0.25)",
                        background: "#0c0b0b",
                        color: "#fff",
                        fontSize: "16px",
                        outline: "none",
                      }}
                    />
                  </>
                )}

                {transactionError && (
                  <p style={{ color: "#ff7777", fontSize: "13px" }}>
                    {transactionError}
                  </p>
                )}

                <button
                  onClick={handleTransaction}
                  disabled={transactionLoading || !account}
                  style={{
                    width: "100%",
                    padding: "15px",
                    border: "none",
                    borderRadius: "10px",
                    background: "#d6ad50",
                    color: "#171313",
                    fontWeight: 700,
                    fontSize: "14px",
                    cursor: transactionLoading ? "not-allowed" : "pointer",
                    opacity: transactionLoading ? 0.6 : 1,
                  }}
                >
                  {transactionLoading
                    ? "Processing..."
                    : "Confirm Transaction"}
                </button>
              </div>
            </div>
          )}

          <section className="overview-grid">
            <motion.div
              className="total-balance-card"
              variants={rise}
              initial="hidden"
              animate="visible"
              whileHover={{ y: -5 }}
            >
              <div className="balance-card-top">
                <div>
                  <span className="card-label">ACCOUNT BALANCE</span>
                  <span className="live-indicator">
                    {loading ? "CONNECTING..." : "LIVE ACCOUNT"}
                  </span>
                </div>

                <button
                  onClick={() => setBalanceVisible(!balanceVisible)}
                  aria-label="Toggle balance visibility"
                >
                  {balanceVisible ? <Eye size={18} /> : <EyeOff size={18} />}
                </button>
              </div>

              <div className="main-balance">
                {loading
                  ? "Loading..."
                  : account && balanceVisible
                    ? formattedBalance
                    : balanceVisible
                      ? "Unavailable"
                      : "₹ •••••••"}
              </div>

              <div className="balance-growth">
                <span>{account?.status ?? "Unavailable"}</span>{" "}
                Account status
              </div>

              <div className="balance-card-footer">
                <div>
                  <small>PRIMARY ACCOUNT</small>
                  <strong>
                    {account
                      ? `•••• ${account.accountNumber.slice(-4)}`
                      : "Loading..."}
                  </strong>
                  <small>{account?.accountType ?? ""}</small>
                </div>

                <div className="balance-watermark">C.</div>
              </div>
            </motion.div>

            <motion.div
              className="metric-card"
              variants={rise}
              initial="hidden"
              animate="visible"
              whileHover={{ y: -5 }}
            >
              <div className="metric-top">
                <div className="metric-icon income-metric">
                  <ArrowDownLeft size={19} />
                </div>
                <span>THIS MONTH INCOME</span>
              </div>

              <strong>
                {loading ? "Loading..." : formatCurrency(monthlyIncome)}
              </strong>

              <small className="metric-positive">
                Successful deposits and transfers received
              </small>

              <div className="metric-bars">
                {[32, 52, 42, 74, 55, 90, 63, 100, 71, 82, 60, 95].map(
                  (height, i) => (
                    <i key={i} style={{ height: `${height}%` }} />
                  )
                )}
              </div>
            </motion.div>

            <motion.div
              className="metric-card"
              variants={rise}
              initial="hidden"
              animate="visible"
              whileHover={{ y: -5 }}
            >
              <div className="metric-top">
                <div className="metric-icon expense-metric">
                  <ArrowUpRight size={19} />
                </div>
                <span>THIS MONTH EXPENSES</span>
              </div>

              <strong>
                {loading ? "Loading..." : formatCurrency(monthlyExpenses)}
              </strong>

              <small className="metric-negative">
                Successful withdrawals and transfers sent
              </small>

              <div className="metric-bars expense-bars">
                {[65, 42, 75, 52, 90, 58, 72, 45, 85, 55, 70, 38].map(
                  (height, i) => (
                    <i key={i} style={{ height: `${height}%` }} />
                  )
                )}
              </div>
            </motion.div>
          </section>

          <motion.section
            className="quick-section"
            initial="hidden"
            animate="visible"
            variants={{
              visible: { transition: { staggerChildren: 0.12 } },
            }}
          >
            <div className="section-title-row">
              <div>
                <div className="section-kicker">YOUR FINANCIAL JOURNEY</div>
                <h3>All-time financial overview</h3>
                <p>Your complete successful transaction totals.</p>
              </div>
            </div>

            <div className="quick-grid">
              <motion.div
                className="metric-card"
                variants={rise}
                whileHover={{ y: -5 }}
              >
                <div className="metric-top">
                  <div className="metric-icon income-metric">
                    <ArrowDownLeft size={19} />
                  </div>
                  <span>ALL-TIME INCOME</span>
                </div>

                <strong>
                  {loading ? "Loading..." : formatCurrency(totalIncome)}
                </strong>

                <small className="metric-positive">
                  Successful deposits and transfers received
                </small>
              </motion.div>

              <motion.div
                className="metric-card"
                variants={rise}
                whileHover={{ y: -5 }}
              >
                <div className="metric-top">
                  <div className="metric-icon expense-metric">
                    <ArrowUpRight size={19} />
                  </div>
                  <span>ALL-TIME EXPENSES</span>
                </div>

                <strong>
                  {loading ? "Loading..." : formatCurrency(totalExpenses)}
                </strong>

                <small className="metric-negative">
                  Successful withdrawals and transfers sent
                </small>
              </motion.div>
            </div>
          </motion.section>

          <motion.section
            className="quick-section"
            initial="hidden"
            animate="visible"
            variants={{
              visible: { transition: { staggerChildren: 0.1 } },
            }}
          >
            <div className="section-title-row">
              <div>
                <div className="section-kicker">FINANCIAL PERFORMANCE</div>
                <h3>Income vs expenses</h3>
                <p>Your last six months of successful transactions.</p>
              </div>
            </div>

            <motion.div
              className="metric-card"
              variants={rise}
              style={{ padding: "24px" }}
            >
              <div
                style={{
                  display: "flex",
                  justifyContent: "flex-end",
                  gap: "20px",
                  marginBottom: "28px",
                  flexWrap: "wrap",
                }}
              >
                <span style={{ color: "#35c77a", fontSize: "12px" }}>
                  ● Income
                </span>
                <span style={{ color: "#f05252", fontSize: "12px" }}>
                  ● Expenses
                </span>
              </div>

              <div
                style={{
                  display: "grid",
                  gridTemplateColumns: "repeat(6, minmax(0, 1fr))",
                  gap: "12px",
                  alignItems: "end",
                  minHeight: "230px",
                }}
              >
                {monthlyAnalytics.map((item, index) => (
                  <div
                    key={`${item.label}-${index}`}
                    style={{
                      display: "flex",
                      flexDirection: "column",
                      alignItems: "center",
                      gap: "12px",
                      minWidth: 0,
                    }}
                  >
                    <div
                      style={{
                        display: "flex",
                        alignItems: "end",
                        justifyContent: "center",
                        gap: "5px",
                        height: "175px",
                        width: "100%",
                        borderBottom: "1px solid rgba(233,185,73,0.2)",
                      }}
                    >
                      <motion.div
                        initial={{ height: 0 }}
                        animate={{
                          height: `${Math.max(
                            item.income > 0 ? 4 : 0,
                            (item.income / chartMaximum) * 100
                          )}%`,
                        }}
                        transition={{
                          duration: 0.8,
                          delay: index * 0.08,
                          ease: "easeOut",
                        }}
                        title={`Income: ${formatCurrency(item.income)}`}
                        style={{
                          width: "25%",
                          maxWidth: "22px",
                          minHeight: item.income > 0 ? "5px" : "0",
                          background:
                            "linear-gradient(180deg, #63e6a5, #238d59)",
                          borderRadius: "6px 6px 0 0",
                          boxShadow: "0 0 12px rgba(53,199,122,0.22)",
                        }}
                      />

                      <motion.div
                        initial={{ height: 0 }}
                        animate={{
                          height: `${Math.max(
                            item.expenses > 0 ? 4 : 0,
                            (item.expenses / chartMaximum) * 100
                          )}%`,
                        }}
                        transition={{
                          duration: 0.8,
                          delay: index * 0.08 + 0.12,
                          ease: "easeOut",
                        }}
                        title={`Expenses: ${formatCurrency(item.expenses)}`}
                        style={{
                          width: "25%",
                          maxWidth: "22px",
                          minHeight: item.expenses > 0 ? "5px" : "0",
                          background:
                            "linear-gradient(180deg, #ff7777, #b91f2b)",
                          borderRadius: "6px 6px 0 0",
                          boxShadow: "0 0 12px rgba(240,82,82,0.2)",
                        }}
                      />
                    </div>

                    <span
                      style={{
                        color: "#b8aa99",
                        fontSize: "12px",
                        fontWeight: 600,
                      }}
                    >
                      {item.label}
                    </span>
                  </div>
                ))}
              </div>

              <div
                style={{
                  marginTop: "24px",
                  paddingTop: "18px",
                  borderTop: "1px solid rgba(255,255,255,0.08)",
                  display: "flex",
                  justifyContent: "space-between",
                  gap: "12px",
                  flexWrap: "wrap",
                }}
              >
                <div>
                  <small style={{ color: "#a99a8c" }}>Six-month income</small>
                  <div style={{ color: "#63d9a0", fontWeight: 700 }}>
                    {formatCurrency(
                      monthlyAnalytics.reduce(
                        (sum, item) => sum + item.income,
                        0
                      )
                    )}
                  </div>
                </div>

                <div>
                  <small style={{ color: "#a99a8c" }}>
                    Six-month expenses
                  </small>
                  <div style={{ color: "#ff7777", fontWeight: 700 }}>
                    {formatCurrency(
                      monthlyAnalytics.reduce(
                        (sum, item) => sum + item.expenses,
                        0
                      )
                    )}
                  </div>
                </div>
              </div>
            </motion.div>
          </motion.section>

          <motion.section
            className="quick-section"
            initial="hidden"
            animate="visible"
            variants={{
              visible: { transition: { staggerChildren: 0.1 } },
            }}
          >
            <div className="section-title-row">
              <div>
                <div className="section-kicker">MOVE WITH FREEDOM</div>
                <h3>Quick actions</h3>
                <p>Everything you need, one touch away.</p>
              </div>
            </div>

            <div className="quick-grid">
              <motion.button
                className="quick-action-card"
                variants={rise}
                whileHover={{ y: -5, scale: 1.015 }}
                whileTap={{ scale: 0.98 }}
                onClick={() => {
                  setActiveAction("TRANSFER");
                  setTransactionAmount("");
                  setRecipientAccountId("");
                  setTransactionMessage("");
                  setTransactionError("");
                }}
              >
                <span className="quick-action-icon violet">
                  <ArrowLeftRight size={21} />
                </span>
                <span className="quick-action-copy">
                  <strong>Transfer money</strong>
                  <small>Send money securely</small>
                </span>
                <Plus size={18} className="quick-plus" />
              </motion.button>

              <motion.button
                className="quick-action-card"
                variants={rise}
                whileHover={{ y: -5, scale: 1.015 }}
                whileTap={{ scale: 0.98 }}
                onClick={() => {
                  setActiveAction("DEPOSIT");
                  setTransactionAmount("");
                  setRecipientAccountId("");
                  setTransactionMessage("");
                  setTransactionError("");
                }}
              >
                <span className="quick-action-icon mint">
                  <ArrowDownLeft size={21} />
                </span>
                <span className="quick-action-copy">
                  <strong>Deposit money</strong>
                  <small>Add funds to account</small>
                </span>
                <Plus size={18} className="quick-plus" />
              </motion.button>

              <motion.button
                className="quick-action-card"
                variants={rise}
                whileHover={{ y: -5, scale: 1.015 }}
                whileTap={{ scale: 0.98 }}
                onClick={() => {
                  setActiveAction("WITHDRAWAL");
                  setTransactionAmount("");
                  setRecipientAccountId("");
                  setTransactionMessage("");
                  setTransactionError("");
                }}
              >
                <span className="quick-action-icon pink">
                  <ArrowUpRight size={21} />
                </span>
                <span className="quick-action-copy">
                  <strong>Withdraw money</strong>
                  <small>Withdraw from account</small>
                </span>
                <Plus size={18} className="quick-plus" />
              </motion.button>
            </div>
          </motion.section>

          <motion.section
            className="transactions-section"
            initial="hidden"
            animate="visible"
            variants={{
              visible: { transition: { staggerChildren: 0.08 } },
            }}
          >
            <div className="section-title-row transaction-title-row">
              <div>
                <div className="section-kicker">YOUR MONEY IN MOTION</div>
                <h3>Recent transactions</h3>
                <p>Live transaction history from your account.</p>
              </div>

              <button className="view-all-button">
                {transactions.length} transactions <span>↗</span>
              </button>
            </div>

            <div className="transaction-panel">
              <div className="transaction-header">
                <span>TRANSACTION</span>
                <span>DATE & TIME</span>
                <span>AMOUNT</span>
                <span>STATUS</span>
                <span />
              </div>

              {loading ? (
                <div className="transaction-row">
                  <span>Loading transactions...</span>
                </div>
              ) : transactions.length === 0 ? (
                <div className="transaction-row">
                  <span>No transactions found for this account.</span>
                </div>
              ) : (
                transactions.map((transaction, index) => {
                  const direction = account
                    ? getTransactionDirection(
                        transaction,
                        account.accountId
                      )
                    : "neutral";

                  const isIncome = direction === "income";
                  const status = transaction.status.toUpperCase();
                  const isSuccess = status === "SUCCESS";

                  return (
                    <motion.div
                      className="transaction-row"
                      key={transaction.transactionId}
                      variants={rise}
                      whileHover={{
                        backgroundColor: "rgba(170, 112, 255, 0.055)",
                      }}
                    >
                      <div className="transaction-person">
                        <div
                          className={`transaction-avatar avatar-${index % 5}`}
                        >
                          {getTransactionInitials(
                            transaction.transactionType
                          )}
                        </div>

                        <div>
                          <strong>{transaction.transactionType}</strong>
                          <small>
                            {transaction.description || "Bank transaction"}
                          </small>
                        </div>
                      </div>

                      <span className="transaction-date">
                        {formatDate(transaction.createdAt)}
                      </span>

                      <strong
                        className={
                          direction === "income"
                            ? "transaction-income"
                            : direction === "expense"
                              ? "transaction-expense"
                              : ""
                        }
                      >
                        {isIncome
                          ? "+"
                          : direction === "expense"
                            ? "−"
                            : ""}
                        {formatCurrency(transaction.amount)}
                      </strong>

                      <span
                        className="transaction-status"
                        style={{
                          color: isSuccess ? "#63d9b0" : "#ff829c",
                        }}
                      >
                        <i
                          style={{
                            backgroundColor: isSuccess
                              ? "#63d9b0"
                              : "#ff829c",
                          }}
                        />
                        {status}
                      </span>

                      <button
                        className="transaction-more"
                        aria-label="Transaction details"
                        title={transaction.transactionId}
                      >
                        <MoreHorizontal size={18} />
                      </button>
                    </motion.div>
                  );
                })
              )}
            </div>
          </motion.section>

          <footer className="credo-footer">
            <span>© 2026 CREDO Financial. Concept banking interface.</span>
            <span>
              <ShieldCheck size={14} /> Your financial world, protected.
            </span>
          </footer>
            </>
          )}
        </div>
      </main>
    </div>
  );
}

export default App;
