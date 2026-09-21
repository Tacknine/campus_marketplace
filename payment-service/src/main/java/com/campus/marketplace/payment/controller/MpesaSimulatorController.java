package com.campus.marketplace.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mpesa/simulator")
public class MpesaSimulatorController {

    @GetMapping("/popup")
    public ResponseEntity<String> simulatePopup() {
        String html = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset='UTF-8'>\n" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>\n" +
                "    <title>M-Pesa Popup Simulator</title>\n" +
                "    <style>\n" +
                "        * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "        body {\n" +
                "            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;\n" +
                "            display: flex;\n" +
                "            justify-content: center;\n" +
                "            align-items: center;\n" +
                "            min-height: 100vh;\n" +
                "            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "            margin: 0;\n" +
                "            padding: 20px;\n" +
                "        }\n" +
                "        .popup {\n" +
                "            background: white;\n" +
                "            border-radius: 20px;\n" +
                "            padding: 40px;\n" +
                "            box-shadow: 0 20px 60px rgba(0,0,0,0.3);\n" +
                "            max-width: 400px;\n" +
                "            width: 100%;\n" +
                "            text-align: center;\n" +
                "            animation: slideIn 0.5s ease-out;\n" +
                "        }\n" +
                "        @keyframes slideIn {\n" +
                "            from { transform: translateY(-50px); opacity: 0; }\n" +
                "            to { transform: translateY(0); opacity: 1; }\n" +
                "        }\n" +
                "        @keyframes pulse {\n" +
                "            0%, 100% { transform: scale(1); }\n" +
                "            50% { transform: scale(1.05); }\n" +
                "        }\n" +
                "        .logo {\n" +
                "            font-size: 48px;\n" +
                "            background: #4CAF50;\n" +
                "            color: white;\n" +
                "            width: 80px;\n" +
                "            height: 80px;\n" +
                "            border-radius: 50%;\n" +
                "            display: flex;\n" +
                "            align-items: center;\n" +
                "            justify-content: center;\n" +
                "            margin: 0 auto 20px;\n" +
                "        }\n" +
                "        .amount {\n" +
                "            font-size: 36px;\n" +
                "            font-weight: bold;\n" +
                "            color: #2d3748;\n" +
                "            margin: 10px 0;\n" +
                "        }\n" +
                "        .details {\n" +
                "            background: #f7fafc;\n" +
                "            border-radius: 10px;\n" +
                "            padding: 15px;\n" +
                "            margin: 20px 0;\n" +
                "            text-align: left;\n" +
                "        }\n" +
                "        .details p {\n" +
                "            margin: 8px 0;\n" +
                "            color: #4a5568;\n" +
                "            display: flex;\n" +
                "            justify-content: space-between;\n" +
                "        }\n" +
                "        .details strong { color: #2d3748; }\n" +
                "        .pin-inputs {\n" +
                "            display: flex;\n" +
                "            justify-content: center;\n" +
                "            gap: 12px;\n" +
                "            margin: 20px 0;\n" +
                "        }\n" +
                "        .pin-input {\n" +
                "            width: 55px;\n" +
                "            height: 65px;\n" +
                "            border: 3px solid #e2e8f0;\n" +
                "            border-radius: 10px;\n" +
                "            font-size: 28px;\n" +
                "            text-align: center;\n" +
                "            transition: all 0.3s;\n" +
                "        }\n" +
                "        .pin-input:focus {\n" +
                "            border-color: #4CAF50;\n" +
                "            outline: none;\n" +
                "            box-shadow: 0 0 0 3px rgba(76, 175, 80, 0.2);\n" +
                "        }\n" +
                "        .btn {\n" +
                "            background: #4CAF50;\n" +
                "            color: white;\n" +
                "            border: none;\n" +
                "            padding: 14px 30px;\n" +
                "            border-radius: 10px;\n" +
                "            font-size: 16px;\n" +
                "            font-weight: bold;\n" +
                "            cursor: pointer;\n" +
                "            width: 100%;\n" +
                "            transition: all 0.3s;\n" +
                "            margin-top: 10px;\n" +
                "        }\n" +
                "        .btn:hover:not(:disabled) {\n" +
                "            background: #388E3C;\n" +
                "            transform: scale(1.02);\n" +
                "        }\n" +
                "        .btn:disabled {\n" +
                "            background: #a0aec0;\n" +
                "            cursor: not-allowed;\n" +
                "        }\n" +
                "        .btn.loading {\n" +
                "            background: #667eea;\n" +
                "            cursor: wait;\n" +
                "        }\n" +
                "        .success {\n" +
                "            color: #4CAF50;\n" +
                "            font-weight: bold;\n" +
                "            margin-top: 15px;\n" +
                "            display: none;\n" +
                "        }\n" +
                "        .timer {\n" +
                "            color: #718096;\n" +
                "            font-size: 14px;\n" +
                "            margin-top: 15px;\n" +
                "            padding-top: 15px;\n" +
                "            border-top: 1px solid #f0f0f0;\n" +
                "        }\n" +
                "        .status-bar {\n" +
                "            background: #f7fafc;\n" +
                "            border-radius: 10px;\n" +
                "            padding: 10px;\n" +
                "            margin-top: 15px;\n" +
                "            font-size: 14px;\n" +
                "            color: #4a5568;\n" +
                "        }\n" +
                "        .status-bar .status.pending { color: #d69e2e; }\n" +
                "        .status-bar .status.success { color: #4CAF50; }\n" +
                "        .status-bar .status.error { color: #e53e3e; }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class='popup'>\n" +
                "        <div class='logo'>ðŸ’³</div>\n" +
                "        <h2 style='color: #2d3748; margin: 0;'>M-PESA</h2>\n" +
                "        <p style='color: #718096; margin: 5px 0;'>Enter your PIN to confirm payment</p>\n" +
                "        <div class='amount'>TSh 10.00</div>\n" +
                "        <div class='details'>\n" +
                "            <p><strong>Order:</strong> #2</p>\n" +
                "            <p><strong>Merchant:</strong> Campus Marketplace</p>\n" +
                "            <p><strong>Phone:</strong> 254708374149</p>\n" +
                "        </div>\n" +
                "        <div class='pin-inputs'>\n" +
                "            <input type='password' class='pin-input' id='pin1' maxlength='1' oninput='moveFocus(this, \"pin2\")' onkeydown='handleBackspace(this, \"pin1\")'>\n" +
                "            <input type='password' class='pin-input' id='pin2' maxlength='1' oninput='moveFocus(this, \"pin3\")' onkeydown='handleBackspace(this, \"pin1\")'>\n" +
                "            <input type='password' class='pin-input' id='pin3' maxlength='1' oninput='moveFocus(this, \"pin4\")' onkeydown='handleBackspace(this, \"pin2\")'>\n" +
                "            <input type='password' class='pin-input' id='pin4' maxlength='1' oninput='validatePin()' onkeydown='handleBackspace(this, \"pin3\")'>\n" +
                "        </div>\n" +
                "        <button class='btn' id='confirmBtn' disabled onclick='confirmPayment()'>Confirm Payment</button>\n" +
                "        <div id='successMessage' class='success'>âœ… Payment Successful!</div>\n" +
                "        <div class='status-bar'>Status: <span class='status pending' id='statusText'>â³ Waiting for PIN...</span></div>\n" +
                "        <div class='timer' id='timer'>â±ï¸ Time remaining: 60s</div>\n" +
                "    </div>\n" +
                "    <script>\n" +
                "        let timerInterval;\n" +
                "        let timeLeft = 60;\n" +
                "        let isProcessing = false;\n" +
                "\n" +
                "        function moveFocus(input, nextId) {\n" +
                "            if (input.value.length >= 1) {\n" +
                "                const next = document.getElementById(nextId);\n" +
                "                if (next) next.focus();\n" +
                "            }\n" +
                "            validatePin();\n" +
                "        }\n" +
                "\n" +
                "        function handleBackspace(input, prevId) {\n" +
                "            if (event.key === 'Backspace' && input.value === '') {\n" +
                "                const prev = document.getElementById(prevId);\n" +
                "                if (prev) { prev.focus(); prev.value = ''; }\n" +
                "            }\n" +
                "            validatePin();\n" +
                "        }\n" +
                "\n" +
                "        function validatePin() {\n" +
                "            const pin1 = document.getElementById('pin1').value;\n" +
                "            const pin2 = document.getElementById('pin2').value;\n" +
                "            const pin3 = document.getElementById('pin3').value;\n" +
                "            const pin4 = document.getElementById('pin4').value;\n" +
                "            const btn = document.getElementById('confirmBtn');\n" +
                "            btn.disabled = !(pin1 && pin2 && pin3 && pin4);\n" +
                "        }\n" +
                "\n" +
                "        function startTimer() {\n" +
                "            const timerDisplay = document.getElementById('timer');\n" +
                "            timerInterval = setInterval(() => {\n" +
                "                timeLeft--;\n" +
                "                timerDisplay.textContent = 'â±ï¸ Time remaining: ' + timeLeft + 's';\n" +
                "                if (timeLeft <= 0) {\n" +
                "                    clearInterval(timerInterval);\n" +
                "                    timerDisplay.textContent = 'â±ï¸ Transaction timeout!';\n" +
                "                    document.getElementById('statusText').textContent = 'âŒ Transaction timeout';\n" +
                "                    document.getElementById('statusText').className = 'status error';\n" +
                "                }\n" +
                "            }, 1000);\n" +
                "        }\n" +
                "\n" +
                "        function confirmPayment() {\n" +
                "            if (isProcessing) return;\n" +
                "            const btn = document.getElementById('confirmBtn');\n" +
                "            const success = document.getElementById('successMessage');\n" +
                "            const statusText = document.getElementById('statusText');\n" +
                "            isProcessing = true;\n" +
                "            btn.disabled = true;\n" +
                "            btn.textContent = 'Processing...';\n" +
                "            btn.className = 'btn loading';\n" +
                "            statusText.textContent = 'â³ Processing...';\n" +
                "            statusText.className = 'status pending';\n" +
                "            setTimeout(() => {\n" +
                "                const isSuccess = Math.random() > 0.1;\n" +
                "                if (isSuccess) {\n" +
                "                    success.style.display = 'block';\n" +
                "                    statusText.textContent = 'âœ… Payment Successful!';\n" +
                "                    statusText.className = 'status success';\n" +
                "                    btn.textContent = 'âœ… Completed';\n" +
                "                    btn.className = 'btn';\n" +
                "                    btn.style.background = '#4CAF50';\n" +
                "                } else {\n" +
                "                    statusText.textContent = 'âŒ Payment Failed';\n" +
                "                    statusText.className = 'status error';\n" +
                "                    btn.textContent = 'âŒ Failed';\n" +
                "                    btn.className = 'btn';\n" +
                "                    btn.style.background = '#e53e3e';\n" +
                "                }\n" +
                "                clearInterval(timerInterval);\n" +
                "                isProcessing = false;\n" +
                "            }, 3000);\n" +
                "        }\n" +
                "\n" +
                "        window.onload = function() { startTimer(); document.getElementById('pin1').focus(); };\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
        
        return ResponseEntity.ok()
            .header("Content-Type", "text/html")
            .body(html);
    }
}