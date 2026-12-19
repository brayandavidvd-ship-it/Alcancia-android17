# Política de Privacidad / Privacy Policy

Última actualización / Last updated: **2026-12-19** · **Alcancía v1.4.0**

---

## Español

Alcancía está diseñada para proteger tu privacidad desde el primer uso.

### 1. Datos almacenados en tu dispositivo
- Todos tus movimientos (ingresos, gastos, ahorros), metas, categorías, listas de compras y preferencias se guardan **exclusivamente de forma local** en tu dispositivo mediante **Android Room (SQLite)** y `SharedPreferences`.
- No existe creación de cuentas, inicio de sesión ni servidores propios del desarrollador.

### 2. Sin anuncios, sin rastreadores, sin telemetría
- Alcancía **no incluye** SDKs de publicidad, analítica de terceros, seguimiento de comportamiento ni envío automático de informes de uso.

### 3. Asistente en la nube opcional (Gemini)
- El uso del asistente de IA es **completamente opcional** y permanece desactivado hasta que tú decidas activarlo e ingresar tu propia clave de API de Gemini.
- Solo cuando envías un mensaje al asistente, la aplicación realiza una solicitud HTTPS directa al endpoint REST oficial de Google Gemini usando tu clave, incluyendo el contexto necesario para responder o proponer acciones.
- La consulta y el tratamiento de dichos mensajes quedan sujetos a la política de privacidad de Google AI / Gemini API aplicable a tu clave.
- Alcancía no intermedia tus datos a través de ningún servidor propio.

### 4. Dictado por voz
- El botón de micrófono utiliza el diálogo de reconocimiento de voz del propio sistema Android (`RecognizerIntent`), sin solicitar permisos peligrosos de grabación en segundo plano.

### 5. Respaldos y seguridad local
- Los archivos JSON de respaldo que exportes se guardan únicamente en la ubicación que tú elijas.
- El bloqueo biométrico y el PIN se validan localmente en tu dispositivo.

### 6. Eliminación de datos
- Puedes borrar tus movimientos o datos desde los *Ajustes* de la aplicación, o eliminar toda la información local desinstalando Alcancía.

---

## English

Alcancía is built to protect your privacy by default.

### 1. On-device storage
- All your transactions (income, expenses, savings), goals, categories, shopping lists, and preferences are stored **exclusively locally** on your device using **Android Room (SQLite)** and `SharedPreferences`.
- There are no user accounts, mandatory logins, or developer-operated backend servers.

### 2. Zero ads, trackers, or telemetry
- Alcancía contains **no** advertising SDKs, third-party analytics, behavioral tracking, or hidden background telemetry.

### 3. Optional cloud assistant (Gemini)
- The AI assistant is **strictly optional** and stays off until you explicitly enable it with your own Gemini API key.
- Only when you send a chat message does the app perform a direct HTTPS request to Google's official Gemini REST endpoint using your key, with the financial context needed to answer or propose actions.
- Messages sent using your own key are governed by Google's applicable Gemini API privacy terms.
- Alcancía does not route your data through any intermediary server.

### 4. Voice dictation
- The microphone button invokes the Android system speech recognizer dialog (`RecognizerIntent`) without requesting persistent microphone permissions.

### 5. Backups & local security
- Exported JSON backup files are saved strictly where you choose.
- Biometric unlock and numeric PIN checks are handled locally on your device.

### 6. Data deletion
- You can clear records inside the app's *Settings*, or delete all local data at any time by uninstalling Alcancía.
