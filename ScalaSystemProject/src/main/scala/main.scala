import scala.swing._
import scala.swing.event._
import java.awt.{Color, Font}
import javax.swing.{BorderFactory, SwingConstants}
import javax.swing.table.{DefaultTableModel, DefaultTableCellRenderer}
import java.text.DecimalFormat

case class Transaction(action: String, amount: Double, balance: Double)

class BankingApp extends MainFrame {
  title = "🏛 Simple Banking System"

  // State
  private var balance: Double = 500.00
  private val transactions = scala.collection.mutable.ListBuffer[Transaction](
    Transaction("Deposit", 500.00, 500.00)
  )

  private val currencyFormat = new DecimalFormat("₱#,##0.00")

  // Colors
  private val bgColor = new Color(23, 23, 23)
  private val cardColor = new Color(33, 33, 33)
  private val accentColor = new Color(76, 175, 80)
  private val textColor = Color.WHITE
  private val errorColor = new Color(244, 67, 54)

  // Components
  private val balanceLabel = new Label(s"Current Balance: ${currencyFormat.format(balance)}") {
    font = new Font("Arial", Font.BOLD, 24)
    foreground = textColor
  }

  private val amountField = new TextField("400.00") {
    columns = 15
    font = new Font("Arial", Font.PLAIN, 16)
    background = cardColor
    foreground = textColor
    border = BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(new Color(60, 60, 60)),
      BorderFactory.createEmptyBorder(8, 12, 8, 12)
    )
  }

  private val messageLabel = new Label("") {
    font = new Font("Arial", Font.PLAIN, 14)
    horizontalAlignment = Alignment.Left
  }

  private val depositButton = new Button("Deposit") {
    font = new Font("Arial", Font.BOLD, 14)
    background = accentColor
    foreground = textColor
  }

  private val withdrawButton = new Button("Withdraw") {
    font = new Font("Arial", Font.BOLD, 14)
    background = new Color(60, 60, 60)
    foreground = textColor
  }

  // Table for transaction history
  private val tableModel = new DefaultTableModel(
    Array[Object]("ID", "Action", "Amount", "Balance"),
    0
  ) {
    override def isCellEditable(row: Int, column: Int) = false
  }

  private val transactionTable = new Table() {
    model = tableModel
    font = new Font("Arial", Font.PLAIN, 13)
    background = cardColor
    foreground = textColor
    gridColor = new Color(60, 60, 60)
    selectionBackground = new Color(76, 175, 80, 50)
    selectionForeground = textColor
    rowHeight = 30
    showGrid = true
  }

  // Initialize table with initial transaction
  updateTransactionTable()

  // Style table header
  transactionTable.peer.getTableHeader.setBackground(new Color(45, 45, 45))
  transactionTable.peer.getTableHeader.setForeground(textColor)
  transactionTable.peer.getTableHeader.setFont(new Font("Arial", Font.BOLD, 13))

  // Center align numeric columns
  val centerRenderer = new DefaultTableCellRenderer()
  centerRenderer.setHorizontalAlignment(SwingConstants.CENTER)
  transactionTable.peer.getColumnModel.getColumn(0).setCellRenderer(centerRenderer)
  transactionTable.peer.getColumnModel.getColumn(2).setCellRenderer(centerRenderer)
  transactionTable.peer.getColumnModel.getColumn(3).setCellRenderer(centerRenderer)

  // Event handlers
  listenTo(depositButton, withdrawButton)

  reactions += {
    case ButtonClicked(`depositButton`) => handleDeposit()
    case ButtonClicked(`withdrawButton`) => handleWithdraw()
  }

  // Layout
  contents = new BorderPanel {
    background = bgColor
    border = BorderFactory.createEmptyBorder(20, 20, 20, 20)

    layout(new BoxPanel(Orientation.Vertical) {
      background = bgColor

      contents += new Label("Simple Banking System") {
        font = new Font("Arial", Font.BOLD, 32)
        foreground = textColor
        horizontalAlignment = Alignment.Center
      }
      contents += Swing.VStrut(20)

      contents += balanceLabel
      contents += Swing.VStrut(20)

      // Amount input section
      contents += new Label("Enter amount") {
        font = new Font("Arial", Font.PLAIN, 14)
        foreground = new Color(180, 180, 180)
        horizontalAlignment = Alignment.Left
      }
      contents += Swing.VStrut(5)
      contents += amountField
      contents += Swing.VStrut(15)

      // Buttons
      contents += new FlowPanel(FlowPanel.Alignment.Left)() {
        background = bgColor
        contents += depositButton
        contents += Swing.HStrut(10)
        contents += withdrawButton
      }
      contents += Swing.VStrut(10)

      // Message label
      contents += messageLabel
      contents += Swing.VStrut(20)

      // Transaction history
      contents += new Label("Transaction History") {
        font = new Font("Arial", Font.BOLD, 20)
        foreground = textColor
        horizontalAlignment = Alignment.Left
      }
      contents += Swing.VStrut(10)
    }) = BorderPanel.Position.North

    layout(new ScrollPane(transactionTable) {
      background = cardColor
      border = BorderFactory.createLineBorder(new Color(60, 60, 60))
    }) = BorderPanel.Position.Center
  }

  // Helper methods
  private def handleDeposit(): Unit = {
    try {
      val amount = amountField.text.toDouble
      if (amount <= 0) {
        Dialog.showMessage(
          parent = this,
          message = "Amount must be positive",
          title = "Invalid Amount",
          messageType = Dialog.Message.Error
        )
      } else {
        balance += amount
        transactions += Transaction("Deposit", amount, balance)
        updateUI()
        Dialog.showMessage(
          parent = this,
          message = s"Successfully deposited ${currencyFormat.format(amount)}\nNew balance: ${currencyFormat.format(balance)}",
          title = "Deposit Confirmed",
          messageType = Dialog.Message.Info
        )
        showMessage("Deposit successful", isError = false)
      }
    } catch {
      case _: NumberFormatException =>
        Dialog.showMessage(
          parent = this,
          message = "Please enter a valid number",
          title = "Invalid Amount",
          messageType = Dialog.Message.Error
        )
    }
  }

  private def handleWithdraw(): Unit = {
    try {
      val amount = amountField.text.toDouble
      if (amount <= 0) {
        Dialog.showMessage(
          parent = this,
          message = "Amount must be positive",
          title = "Invalid Amount",
          messageType = Dialog.Message.Error
        )
      } else if (amount > balance) {
        Dialog.showMessage(
          parent = this,
          message = s"Insufficient funds\nCurrent balance: ${currencyFormat.format(balance)}",
          title = "Withdrawal Failed",
          messageType = Dialog.Message.Error
        )
      } else {
        balance -= amount
        transactions += Transaction("Withdraw", amount, balance)
        updateUI()
        Dialog.showMessage(
          parent = this,
          message = s"Successfully withdrew ${currencyFormat.format(amount)}\nNew balance: ${currencyFormat.format(balance)}",
          title = "Withdrawal Confirmed",
          messageType = Dialog.Message.Info
        )
        showMessage("Withdrawal successful", isError = false)
      }
    } catch {
      case _: NumberFormatException =>
        Dialog.showMessage(
          parent = this,
          message = "Please enter a valid number",
          title = "Invalid Amount",
          messageType = Dialog.Message.Error
        )
    }
  }

  private def updateUI(): Unit = {
    balanceLabel.text = s"Current Balance: ${currencyFormat.format(balance)}"
    updateTransactionTable()
  }

  private def updateTransactionTable(): Unit = {
    tableModel.setRowCount(0)
    transactions.zipWithIndex.foreach { case (tx, idx) =>
      tableModel.addRow(Array[Object](
        idx.toString,
        tx.action,
        currencyFormat.format(tx.amount),
        currencyFormat.format(tx.balance)
      ))
    }
  }

  private def showMessage(msg: String, isError: Boolean): Unit = {
    messageLabel.text = msg
    messageLabel.foreground = if (isError) errorColor else accentColor

    // Clear message after 3 seconds
    new Thread(() => {
      Thread.sleep(3000)
      Swing.onEDT {
        messageLabel.text = ""
      }
    }).start()
  }

  // Window properties
  size = new Dimension(800, 700)
  centerOnScreen()
}

object BankingSystem extends SimpleSwingApplication {
  def top = new BankingApp
}