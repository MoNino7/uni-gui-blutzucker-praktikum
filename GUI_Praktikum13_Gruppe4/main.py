import tkinter as tk
from tkinter import messagebox

# Function to calculate the check digit using the Luhn formula
def calculate_check_digit(number):
    digits = [int(digit) for digit in str(number)]
    for i in range(len(digits) - 2, -1, -2):
        digits[i] *= 2
        if digits[i] > 9:
            digits[i] -= 9
    checksum = sum(digits) % 10
    return checksum

# Function to validate the number using the Luhn formula
def validate_number(number):
    digits = [int(digit) for digit in str(number)]
    for i in range(len(digits) - 2, -1, -2):
        digits[i] *= 2
        if digits[i] > 9:
            digits[i] -= 9
    checksum = sum(digits) % 10
    return checksum == 0

# Function to open the Luhn formula test dialog
def luhn_test_dialog():
    # Create a new dialog window
    dialog = tk.Toplevel(root)
    dialog.geometry("400x300")
    dialog.title("Luhn-Formel-Test")

    # Fenster zentrieren
    dialog_width = 400
    dialog_height = 300
    screen_width = dialog.winfo_screenwidth()
    screen_height = dialog.winfo_screenheight()
    x_position = (screen_width // 2) - (dialog_width // 2)
    y_position = (screen_height // 2) - (dialog_height // 2)
    dialog.geometry(f"{dialog_width}x{dialog_height}+{x_position}+{y_position}")

    # Label for instructions
    label = tk.Label(dialog, text="Bitte geben Sie eine Zahl ein:")
    label.pack(pady=10)

    # Entry field for the number
    number_entry = tk.Entry(dialog, width=20)
    number_entry.pack(pady=10)

    # Variable to store the selected option (Calculate check digit or Validate number)
    selected_option = tk.StringVar(value="Prüfziffer berechnen")

    # Radio buttons to select whether to calculate the check digit or validate the number
    radio_button1 = tk.Radiobutton(dialog, text="Prüfziffer berechnen", variable=selected_option, value="Prüfziffer berechnen")
    radio_button1.pack(pady=5)

    radio_button2 = tk.Radiobutton(dialog, text="Zahl überprüfen", variable=selected_option, value="Zahl überprüfen")
    radio_button2.pack(pady=5)

    # Label to display the result
    result_label = tk.Label(dialog, text="Ergebnis: ", font=("Arial", 14))
    result_label.pack(pady=10)

    # Function to process the input and calculate or validate the number
    def process_input(event=None):
        input_value = number_entry.get()

        if not input_value.isdigit():
            messagebox.showerror("Ungültige Eingabe", "Bitte geben Sie nur Zahlen ein.")
            return

        if selected_option.get() == "Prüfziffer berechnen":
            check_digit = calculate_check_digit(input_value)
            result_label.config(text=f"Prüfziffer: {check_digit}")
        elif selected_option.get() == "Zahl überprüfen":
            is_valid = validate_number(input_value)
            result_label.config(text=f"Gültig: {'Ja' if is_valid else 'Nein'}")

        # Change the entry field color based on validity
        if selected_option.get() == "Zahl überprüfen":
            number_entry.config(bg="lightgreen" if is_valid else "lightcoral")

    # Button to process the input
    process_button = tk.Button(dialog, text="Luhn-Formel", command=process_input)
    process_button.pack(pady=10)

    # Bind the Enter key to process the input
    dialog.bind('<Return>', process_input)

    # Button to close the dialog
    close_button = tk.Button(dialog, text="Verlassen", command=dialog.destroy)
    close_button.pack(pady=5)

# Function to close the main window
def close_program():
    root.quit()

# Main window setup
root = tk.Tk()
root.geometry("500x350")
root.title("Luhn-Formel GUI")


# Bildschirmgröße ermitteln, um das Fenster zu zentrieren
window_width = 500
window_height = 350
screen_width = root.winfo_screenwidth()
screen_height = root.winfo_screenheight()
x_position = (screen_width // 2) - (window_width // 2)
y_position = (screen_height // 2) - (window_height // 2)

# Fenstergröße und Position setzen
root.geometry(f"{window_width}x{window_height}+{x_position}+{y_position}")

# Create the menu bar
menu_bar = tk.Menu(root)

# "File" menu with "Quit" option
file_menu = tk.Menu(menu_bar, tearoff=0)
file_menu.add_command(label="Beenden", command=close_program)
menu_bar.add_cascade(label="Datei", menu=file_menu)

# "Luhn-Formel-Test" menu item to open the Luhn formula test dialog
menu_bar.add_command(label="Luhn-Formel-Test", command=luhn_test_dialog)

# Add the menu to the main window
root.config(menu=menu_bar)

# Run the main loop to display the window
root.mainloop()