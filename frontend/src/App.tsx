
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

function App() {
  const [balanceVisible, setBalanceVisible] = useState(true);
  const [activeNav, setActiveNav] = useState("Overview");

  const [customer, setCustomer] = useState<Customer | null>(null);
  const [account, setAccount] = useState<Account | null>(null);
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
        setAccount(primaryAccount);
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
              {activeNav === label && (
                <motion.i layoutId="nav-indicator" />
              )}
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
                  {balanceVisible ? (
                    <Eye size={18} />
                  ) : (
                    <EyeOff size={18} />
                  )}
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
                <span>MONTHLY INCOME</span>
              </div>
              <strong>—</strong>
              <small className="metric-positive">
                Not available <span>Awaiting analytics</span>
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
                <span>MONTHLY EXPENSES</span>
              </div>
              <strong>—</strong>
              <small className="metric-negative">
                Not available <span>Awaiting analytics</span>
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
              {[
                {
                  title: "Transfer money",
                  desc: "Send money securely",
                  icon: ArrowLeftRight,
                  tone: "violet",
                },
                {
                  title: "Deposit money",
                  desc: "Add funds to account",
                  icon: ArrowDownLeft,
                  tone: "mint",
                },
                {
                  title: "View statement",
                  desc: "Explore your activity",
                  icon: Download,
                  tone: "pink",
                },
              ].map(({ title, desc, icon: Icon, tone }) => (
                <motion.button
                  className="quick-action-card"
                  key={title}
                  variants={rise}
                  whileHover={{ y: -5, scale: 1.015 }}
                  whileTap={{ scale: 0.98 }}
                >
                  <span className={`quick-action-icon ${tone}`}>
                    <Icon size={21} />
                  </span>
                  <span className="quick-action-copy">
                    <strong>{title}</strong>
                    <small>{desc}</small>
                  </span>
                  <Plus size={18} className="quick-plus" />
                </motion.button>
              ))}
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
                        <div className={`transaction-avatar avatar-${index % 5}`}>
                          {getTransactionInitials(
                            transaction.transactionType
                          )}
                        </div>

                        <div>
                          <strong>
                            {transaction.transactionType}
                          </strong>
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
                        {isIncome ? "+" : direction === "expense" ? "−" : ""}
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
        </div>
      </main>
    </div>
  );
}

export default App;
