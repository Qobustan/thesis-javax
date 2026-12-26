## 📋 Übersicht der Anforderungen

## **Kernfunktionalitäten**

### **Benutzerrollen**
- 3 Rollen: Studenten, Betreuer, Administratoren

### **Authentifizierung**
- GitHub OAuth

### **Betreuer-Profile**
- Name  
- Kontakt  
- Tags (Fachgebiete)  
- Dateien  
- Links  
- Themenvorschläge  

### **Dateien**
- Unterstützte Formate: PDF, ZIP (Download), Markdown (HTML-Rendering)  
- Max. Größe: 10 MB  
- Metadaten

### **Themen**
- Titel  
- Beschreibung (Markdown)  
- Anforderungen (Veranstaltungen)  
- Tags  
- Dateien  
- Links  

### **Browsen & Filtern**
- Personen und Themen nach Interessen filtern

### **Matching**
- Studenten <-> Themen/Betreuer basierend auf:
  - Veranstaltungen
  - Interessen

---

## **Technische Anforderungen**

### **Architektur**
- Onion-Architecture  
- Verifiziert mit ArchUnit / Gradle-Submodulen

### **Sicherheit**
- XSS-Prävention (kein `<script>` in Markdown)  
- Autorisierung

### **Concurrency**
- Keine Race-Conditions  
- Optimistic Locking

### **Administrator-Konfiguration**
- Aus Konfigurationsdatei  
- Kein Recompile nötig
