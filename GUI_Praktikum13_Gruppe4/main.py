import tkinter as tk
from tkinter import messagebox
import customtkinter as CTK

# Funktion zur Berechnung der Prüfziffer nach der Luhn-Formel
def Prüfziffer_berechnen(number):
    digits = [int(d) for d in str(number)]
    for i in range(len(digits) - 2, -1, -2):
        digits[i] *= 2
        if digits[i] > 9:
            digits[i] -= 9
    checksum = sum(digits) * 9 % 10
    return checksum

# Funktion zur Überprüfung einer Zahl nach der Luhn-Formel
def Zahl_Überprüfen(number):
    digits = [int(d) for d in str(number)]
    checksum = digits.pop(-1)
    return Prüfziffer_berechnen("".join(map(str, digits))) == checksum

# Funktion zum Öffnen des Luhn-Formel-Test-Fensters
def Luhnformel_test():

    rootLF = CTK.CTkToplevel(root)
    rootLF.geometry("400x420")
    rootLF.title("Luhn-Formel-Test")

    # Label hinzufügen
    label = CTK.CTkLabel(rootLF, text="Bitte geben Sie eine Zahl ein:")
    label.pack(pady=10)

    # Eingabefeld (Edit-Feld) hinzufügen
    entry_feld = CTK.CTkEntry(rootLF, width=100)
    entry_feld.pack(pady=5)

    # Variable für die Radio-Buttons (Speichert die Auswahl)
    auswahl_var = tk.StringVar(value="Prüfziffer berechnen")

    # Radio-Buttons erstellen
    radio1 = CTK.CTkRadioButton(rootLF, text="Prüfziffer berechnen", variable=auswahl_var, value="Prüfziffer berechnen")
    radio1.pack(pady=5)

    radio2 = CTK.CTkRadioButton(rootLF, text="Zahl überprüfen", variable=auswahl_var, value="Zahl überprüfen")
    radio2.pack(pady=5)

    # Ergebnisanzeige
    result_label = CTK.CTkLabel(rootLF, text="Ergebnis: ", font=("Arial", 20))
    result_label.pack(pady=10)

    # Button auswählen
    def L_luhn():
        input_value = entry_feld.get()
        if not input_value.isdigit():
            messagebox.showerror("Ungültige Eingabe", "Bitte geben Sie nur Zahlen ein.")
            return

        if auswahl_var.get() == "Prüfziffer berechnen":  # Prüfziffer berechnen
            result = Prüfziffer_berechnen(input_value)
            result_label.configure(text=f"Prüfziffer: {result}")
        elif auswahl_var.get() == "Zahl überprüfen":  # Zahl überprüfen
            is_valid = Zahl_Überprüfen(input_value)
            result_label.configure(text=f"Gültig: {'Ja' if is_valid else 'Nein'}")

        if not is_valid:
            entry_feld.configure(fg_color="red")  
        else:
            entry_feld.configure(fg_color="green")

    # Buttons erstellen
    LuhnFormel = CTK.CTkButton(rootLF, text="Luhn-Formel", command=L_luhn)
    LuhnFormel.pack(pady=10)

    verlassen = CTK.CTkButton(rootLF, text="Verlassen", command=rootLF.destroy)
    verlassen.pack(padx=5)


def programm_beenden():
    root.destroy()

# Hauptfenster erstellen

CTK.set_appearance_mode("light")
CTK.set_default_color_theme("dark-blue")

root = CTK.CTk()
root.geometry("500x350")

Frame=CTK.CTkFrame(master=root);
Frame.pack(pady=20,padx=50,fill="both",expand=True)

# Menüleiste erstellen
menüleiste = tk.Menu(root)

datei_menu = tk.Menu(menüleiste, tearoff=0)
datei_menu.add_command(label="Beenden", command=programm_beenden)
menüleiste.add_cascade(label="Datei", menu=datei_menu)

menüleiste.add_command(label="Luhn-Formel-Test", command=Luhnformel_test)

# Menüleiste dem Fenster hinzufügen
root.config(menu=menüleiste)

# Hauptschleife starten
root.mainloop()
