import tkinter as tk
from tkinter import messagebox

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

    rootLF = tk.Toplevel(root)
    rootLF.geometry("400x420")
    rootLF.title("Luhn-Formel-Test")

    # Label hinzufügen
    label = tk.Label(rootLF, text="Bitte geben Sie eine Zahl ein:")
    label.pack(pady=10)

    # Eingabefeld (Edit-Feld) hinzufügen
    entry_feld = tk.Entry(rootLF, width=30)
    entry_feld.pack(pady=10)

    # Variable für die Radio-Buttons (Speichert die Auswahl)
    auswahl_var = tk.StringVar(value="Prüfziffer berechnen")

    # Radio-Buttons erstellen
    radio1 = tk.Radiobutton(rootLF, text="Prüfziffer berechnen", variable=auswahl_var, value="Prüfziffer berechnen")
    radio1.place(x=100, y=80)

    radio2 = tk.Radiobutton(rootLF, text="Zahl überprüfen", variable=auswahl_var, value="Zahl überprüfen")
    radio2.place(x=100, y=100)

    # Ergebnisanzeige
    result_label = tk.Label(rootLF, text="Ergebnis: ", font=("Arial", 12))
    result_label.place(x=100, y=200)

    # Button auswählen
    def L_luhn():
        input_value = entry_feld.get()
        if not input_value.isdigit():
            messagebox.showerror("Ungültige Eingabe", "Bitte geben Sie nur Zahlen ein.")
            return

        if auswahl_var.get() == "Prüfziffer berechnen":  # Prüfziffer berechnen
            result = Prüfziffer_berechnen(input_value)
            result_label.config(text=f"Prüfziffer: {result}")
        elif auswahl_var.get() == "Zahl überprüfen":  # Zahl überprüfen
            is_valid = Zahl_Überprüfen(input_value)
            result_label.config(text=f"Gültig: {'Ja' if is_valid else 'Nein'}")

    # Buttons erstellen
    LuhnFormel = tk.Button(rootLF, text="Luhn-Formel", command=L_luhn)
    LuhnFormel.place(x=160, y=150)

    verlassen = tk.Button(rootLF, text="Verlassen", command=rootLF.destroy)
    verlassen.place(x=170, y=250)

# Funktion für das Menü "Beenden"
def programm_beenden():
    root.destroy()

# Hauptfenster erstellen
root = tk.Tk()
root.title("Menü-Beispiel")
root.geometry("400x300")

# Menüleiste erstellen
menüleiste = tk.Menu(root)

# Menü "Datei" erstellen
datei_menu = tk.Menu(menüleiste, tearoff=0)
datei_menu.add_command(label="Beenden", command=programm_beenden)
menüleiste.add_cascade(label="Datei", menu=datei_menu)

# Menü "Luhn-Formel-Test" erstellen
menüleiste.add_command(label="Luhn-Formel-Test", command=Luhnformel_test)

# Menüleiste dem Fenster hinzufügen
root.config(menu=menüleiste)

# Hauptschleife starten
root.mainloop()
