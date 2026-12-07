Nexa POS - PHP API (Assignment 3)
1. Copy this folder "nexapos" to C:\xampp\htdocs\  (www for WAMP/Laragon). Start Apache.
2. Test in the browser:  http://localhost/nexapos/products.php   -> []  (JSON array)
3. Emulator: api_base_url = http://10.0.2.2/nexapos/   (already set in strings.xml)
   Real phone: change api_base_url in app/src/main/res/values/strings.xml to
   http://<PC IP from ipconfig>/nexapos/  (same Wi-Fi, firewall must allow Apache).
data.json must be writable by Apache. It starts with empty lists.
