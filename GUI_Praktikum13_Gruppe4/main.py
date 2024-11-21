import tkinter as tk
from tkinter import messagebox

# Funktion für die Menüoptionen

def programm_beenden():
    root.destroy()



# Berechnung basierend auf der Auswahl
#def berechnen():


def Luhnformel_test():
    rootLF=tk.Tk()
    rootLF.geometry("400x420")
    rootLF.title("Luhn-Formel-Test")

    # Label hinzufügen
    label = tk.Label(rootLF, text="Bitte geben Sie eine Zahl ein:")
    label.pack(pady=10)

    # Eingabefeld (Edit-Feld) hinzufügen
    entry_feld = tk.Entry(rootLF, width=30)
    entry_feld.pack(pady=10)

    # Variable für die Radio-Buttons (Speichert die Auswahl)
    auswahl_var = tk.StringVar(value="Keine Auswahl")

    # Radio-Buttons erstellen
    radio1 = tk.Radiobutton(rootLF, text="Prüfziffer berechnen", variable=auswahl_var, value="Prüfziffer berechnen")
    radio1.pack()

    radio2 = tk.Radiobutton(rootLF, text="Zahl überprüfen", variable=auswahl_var, value="Zahl überprüfen")
    radio2.pack()

    LuhnFormel = tk.Button(rootLF, text="Luhn-Formel")
    LuhnFormel.pack(pady=20)

    verlassen = tk.Button(rootLF,text = "Verlassen", command=rootLF.destroy)
    verlassen.pack(pady=20)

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

# Menü "Luhnformel" erstellen
Luhnformel_test_menu = tk.Menu(menüleiste, tearoff=0)
menüleiste.add_cascade(label="Luhn-Formel-Test", command=Luhnformel_test)

# Menüleiste dem Fenster hinzufügen
root.config(menu=menüleiste)

# Hauptschleife starten
root.mainloop()