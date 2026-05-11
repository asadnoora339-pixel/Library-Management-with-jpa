     
package Controllers;

import DAO.BookDAO;
import DAO.BorrowDAO;
import DAO.StudentDAO;
import Models.Book;
import Models.Borrow;
import Models.Student;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class BorrowController implements Initializable {

    @FXML
    private ComboBox<Integer> booksCombobox;

    @FXML
    private ComboBox<Integer> studentsCombobox;

    @FXML
    private DatePicker borrowDate;

    @FXML
    private DatePicker returnDate;

    @FXML
    private CheckBox status;

    @FXML
    private TableView<Borrow> table;

    @FXML
    private TableColumn<Borrow, Integer> borrowIdTC;

    @FXML
    private TableColumn<Borrow, Integer> bookIdTC;

    @FXML
    private TableColumn<Borrow, Integer> studentIdTC;

    @FXML
    private TableColumn<Borrow, LocalDate> borrowDateTC;

    @FXML
    private TableColumn<Borrow, LocalDate> returnDateTC;

    @FXML
    private TableColumn<Borrow, Boolean> statusTC;

    private final BookDAO bookDAO = new BookDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final BorrowDAO borrowDAO = new BorrowDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        borrowIdTC.setCellValueFactory(new PropertyValueFactory<>("borrowId"));
        bookIdTC.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        studentIdTC.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        borrowDateTC.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        returnDateTC.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        statusTC.setCellValueFactory(new PropertyValueFactory<>("status"));

        loadComboBoxes();

        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue == null) {
                        return;
                    }

                    booksCombobox.setValue(newValue.getBookId());
                    studentsCombobox.setValue(newValue.getStudentId());
                    borrowDate.setValue(newValue.getBorrowDate());
                    returnDate.setValue(newValue.getReturnDate());
                    status.setSelected(newValue.getStatus());
                }
        );
    }

    private void loadComboBoxes() {
        booksCombobox.getItems().clear();
        studentsCombobox.getItems().clear();

        booksCombobox.getItems().addAll(bookDAO.getAllBooksIds());
        studentsCombobox.getItems().addAll(studentDAO.getAllStudentsIds());
    }

    @FXML
    private void viewHandle(ActionEvent event) {
        List<Borrow> borrows = borrowDAO.findAll();
        table.getItems().setAll(borrows);
    }

    @FXML
    private void borrowHandle(ActionEvent event) {

        if (!borrowValidator()) {
            showWarningAlert(
                    "Invalid Input",
                    "Missing Data",
                    "Please select book id, student id, and borrow date."
            );
            return;
        }

        Integer bookId = booksCombobox.getValue();
        Integer studentId = studentsCombobox.getValue();

        Book book = bookDAO.findById(bookId);
        Student student = studentDAO.findById(studentId);

        if (book == null || student == null) {
            showWarningAlert(
                    "Invalid Data",
                    "Book or Student Not Found",
                    "Please select valid book and student IDs."
            );
            return;
        }

        Borrow borrow = new Borrow(student, book, borrowDate.getValue());

        boolean success = borrowDAO.insertOne(borrow);

        if (success) {
            clear();
            viewHandle(event);
            showInfoAlert("Success", "Borrow added successfully.");
        } else {
            showWarningAlert("Error", "Insert Failed", "Borrow record was not saved.");
        }
    }

    @FXML
    private void returnHandle(ActionEvent event) {

        Borrow selectedBorrow = table.getSelectionModel().getSelectedItem();

        if (selectedBorrow == null) {
            showWarningAlert(
                    "No Selection",
                    "No Record Selected",
                    "Please select a borrow record from the table."
            );
            return;
        }

        if (returnDate.getValue() == null) {
            showWarningAlert(
                    "Invalid Input",
                    "Missing Return Date",
                    "Please select return date."
            );
            return;
        }

        selectedBorrow.setReturnDate(returnDate.getValue());
        selectedBorrow.setStatus(true);

        boolean success = borrowDAO.updateOne(selectedBorrow);

        if (success) {
            clear();
            viewHandle(event);
            showInfoAlert("Success", "Book returned successfully.");
        } else {
            showWarningAlert("Error", "Update Failed", "Return record was not updated.");
        }
    }

    @FXML
    private void deleteHandle(ActionEvent event) {

        Borrow selectedBorrow = table.getSelectionModel().getSelectedItem();

        if (selectedBorrow == null) {
            showWarningAlert(
                    "No Selection",
                    "No Record Selected",
                    "Please select a borrow record from the table."
            );
            return;
        }

        boolean confirm = showConfirmationAlert(
                "Delete Confirmation",
                "Are you sure?",
                "Do you want to delete this borrow record?"
        );

        if (confirm) {
            boolean success = borrowDAO.deleteOne(selectedBorrow);

            if (success) {
                clear();
                viewHandle(event);
                showInfoAlert("Success", "Borrow record deleted successfully.");
            } else {
                showWarningAlert("Error", "Delete Failed", "Borrow record was not deleted.");
            }
        }
    }

    @FXML
    private void borrowedBooksHandle(ActionEvent event) {
        List<Borrow> borrowedBooks = borrowDAO.findBorrowedBooks();
        table.getItems().setAll(borrowedBooks);
    }

    @FXML
    private void searchbyIds(ActionEvent event) {

        Integer bookId = booksCombobox.getValue();
        Integer studentId = studentsCombobox.getValue();

        if (bookId == null || studentId == null) {
            showWarningAlert(
                    "Invalid Search",
                    "Missing IDs",
                    "Please select both book id and student id."
            );
            return;
        }

        List<Borrow> result = borrowDAO.searchByIds(bookId, studentId);
        table.getItems().setAll(result);
    }

    private boolean borrowValidator() {
        return booksCombobox.getValue() != null
                && studentsCombobox.getValue() != null
                && borrowDate.getValue() != null;
    }

    private void clear() {
        booksCombobox.setValue(null);
        studentsCombobox.setValue(null);
        borrowDate.setValue(null);
        returnDate.setValue(null);
        status.setSelected(false);
        table.getSelectionModel().clearSelection();
    }

    private void showWarningAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmationAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait();

        return result.isPresent() && result.get() == ButtonType.OK;
    }
}