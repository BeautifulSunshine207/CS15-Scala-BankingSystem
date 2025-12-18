import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.layout.*
import scalafx.geometry.Insets
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.*

import scala.language.postfixOps

/** Transaction model WITH properties (required for TableView) */
class Transaction(action: String, amount: Double, balance: Double):
  val actionProperty  = StringProperty(action)
  val amountProperty  = DoubleProperty(amount)
  val balanceProperty = DoubleProperty(balance)

object BankApp extends JFXApp3:

  private var balance: Double = 500.0

  override def start(): Unit =
    stage = new PrimaryStage:
      title = "Simple Banking System"

      // ===== DATA =====
      val transactions = ObservableBuffer[Transaction]()

      // ===== UI COMPONENTS =====
      val balanceLabel = new Label:
        text = f"Current Balance: $$${balance}%.2f"
        style = "-fx-font-size: 18px; -fx-font-weight: bold;"

      val amountField = new TextField:
        promptText = "Enter amount"

      val depositButton  = new Button("Deposit")
      val withdrawButton = new Button("Withdraw")

      // ===== TABLE =====
      val table = new TableView[Transaction](transactions):
        columns ++= Seq(
          new TableColumn[Transaction, String]("Action"):
            cellValueFactory = _.value.actionProperty
            prefWidth = 150

          new TableColumn[Transaction, Number]("Amount"):
          cellValueFactory = _.value.amountProperty
          prefWidth = 150

          new TableColumn[Transaction, Number]("Balance"):
          cellValueFactory = _.value.balanceProperty
          prefWidth = 150
        )

      // ===== POPUP FUNCTION =====
      def showPopup(titleText: String, message: String, alertType: Alert.AlertType): Unit =
        val alert = new Alert(alertType)
        alert.title = titleText
        alert.headerText = None
        alert.contentText = message
        alert.showAndWait()

      // ===== BUTTON ACTIONS =====
      depositButton.onAction = _ =>
        val amount = amountField.text.value.toDoubleOption.getOrElse(0.0)
        if amount > 0 then
          balance += amount
          balanceLabel.text = f"Current Balance: $$${balance}%.2f"
          transactions += new Transaction("Deposit", amount, balance)
          showPopup("Deposit Successful", f"$$$amount%.2f deposited.", Alert.AlertType.Information)
        else
          showPopup("Invalid Amount", "Please enter a valid amount.", Alert.AlertType.Error)
        amountField.clear()

      withdrawButton.onAction = _ =>
        val amount = amountField.text.value.toDoubleOption.getOrElse(0.0)
        if amount <= 0 then
          showPopup("Invalid Amount", "Please enter a valid amount.", Alert.AlertType.Error)
        else if amount > balance then
          showPopup("Withdrawal Failed", "Insufficient funds.", Alert.AlertType.Error)
        else
          balance -= amount
          balanceLabel.text = f"Current Balance: $$${balance}%.2f"
          transactions += new Transaction("Withdraw", amount, balance)
          showPopup("Withdrawal Successful", f"$$$amount%.2f withdrawn.", Alert.AlertType.Information)
        amountField.clear()

      // ===== LAYOUT =====
      scene = new Scene(600, 500):
        root = new VBox(15):
          padding = Insets(20)
          style = "-fx-background-color: #0f172a;"

          children = Seq(
            new Label("🏦 Simple Banking System"):
              style = "-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;",

              balanceLabel,
            amountField,

            new HBox(10):
              children = Seq(depositButton, withdrawButton),

          new Label("📜 Transaction History"):
            style = "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;",

          table
          )
