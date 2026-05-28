<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="org.example.talkingplace.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    String nickname = user.getNickname() != null ? user.getNickname() : user.getUsername();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>聊天室 - TalkingPlace</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            background: #f0f2f5;
            height: 100vh;
            display: flex;
            flex-direction: column;
            overflow: hidden;
        }
        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            padding: 12px 30px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 2px 10px rgba(0,0,0,0.15);
            flex-shrink: 0;
        }
        .header h1 { font-size: 20px; }
        .header .user-info { display: flex; align-items: center; gap: 15px; }
        .header .user-info span { font-size: 14px; opacity: 0.9; }
        .online-badge {
            background: rgba(255,255,255,0.2);
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 13px;
            display: flex;
            align-items: center;
            gap: 5px;
        }
        .online-dot {
            width: 8px; height: 8px;
            background: #52c41a;
            border-radius: 50%;
            display: inline-block;
        }
        .header .btn-logout {
            background: rgba(255,255,255,0.2);
            color: #fff;
            border: 1px solid rgba(255,255,255,0.3);
            padding: 8px 18px;
            border-radius: 6px;
            cursor: pointer;
            font-size: 13px;
            transition: background 0.3s;
            text-decoration: none;
        }
        .header .btn-logout:hover { background: rgba(255,255,255,0.35); }
        .chat-wrapper {
            flex: 1;
            display: flex;
            justify-content: center;
            padding: 15px;
            min-height: 0;
        }
        .chat-container {
            width: 100%;
            max-width: 800px;
            background: #fff;
            border-radius: 12px;
            box-shadow: 0 4px 20px rgba(0,0,0,0.08);
            display: flex;
            flex-direction: column;
            overflow: hidden;
        }
        .messages-area {
            flex: 1;
            overflow-y: auto;
            padding: 20px;
            display: flex;
            flex-direction: column;
            gap: 12px;
            background: #fafafa;
        }
        .messages-area::-webkit-scrollbar { width: 6px; }
        .messages-area::-webkit-scrollbar-track { background: transparent; }
        .messages-area::-webkit-scrollbar-thumb { background: #ccc; border-radius: 3px; }
        .msg-row { display: flex; gap: 10px; align-items: flex-start; }
        .msg-row.self { flex-direction: row-reverse; }
        .msg-avatar {
            width: 38px; height: 38px;
            border-radius: 50%;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 14px;
            font-weight: bold;
            flex-shrink: 0;
        }
        .msg-row.self .msg-avatar { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
        .msg-bubble {
            max-width: 65%;
            padding: 10px 15px;
            border-radius: 12px;
            font-size: 14px;
            line-height: 1.6;
            word-break: break-word;
            position: relative;
        }
        .msg-row:not(.self) .msg-bubble {
            background: #fff;
            border: 1px solid #eee;
            border-top-left-radius: 4px;
        }
        .msg-row.self .msg-bubble {
            background: #667eea;
            color: #fff;
            border-top-right-radius: 4px;
        }
        .msg-sender {
            font-size: 12px;
            color: #999;
            margin-bottom: 3px;
        }
        .msg-row.self .msg-sender { color: rgba(255,255,255,0.7); }
        .msg-time {
            font-size: 11px;
            color: #bbb;
            margin-top: 4px;
            text-align: right;
        }
        .msg-row.self .msg-time { color: rgba(255,255,255,0.6); }
        .input-area {
            padding: 15px 20px;
            border-top: 1px solid #eee;
            display: flex;
            gap: 10px;
            background: #fff;
            flex-shrink: 0;
        }
        .input-area input {
            flex: 1;
            padding: 12px 15px;
            border: 2px solid #e0e0e0;
            border-radius: 24px;
            font-size: 14px;
            outline: none;
            transition: border-color 0.3s;
        }
        .input-area input:focus { border-color: #667eea; }
        .input-area button {
            padding: 12px 24px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            border: none;
            border-radius: 24px;
            font-size: 14px;
            font-weight: bold;
            cursor: pointer;
            transition: opacity 0.3s;
            white-space: nowrap;
        }
        .input-area button:hover { opacity: 0.9; }
        .empty-chat {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            flex: 1;
            color: #ccc;
        }
        .empty-chat .icon { font-size: 48px; margin-bottom: 15px; }
        .empty-chat p { font-size: 15px; }
    </style>
</head>
<body>
    <div class="header">
        <div style="display:flex;align-items:center;gap:20px;">
            <h1>TalkingPlace</h1>
            <div class="online-badge">
                <span class="online-dot"></span>
                在线：<strong id="onlineCount">0</strong> 人
            </div>
        </div>
        <div class="user-info">
            <span><%= nickname %></span>
            <a href="<%= request.getContextPath() %>/logout" class="btn-logout">退出</a>
        </div>
    </div>

    <div class="chat-wrapper">
        <div class="chat-container">
            <div class="messages-area" id="messagesArea">
                <div class="empty-chat" id="emptyHint">
                    <div class="icon">💬</div>
                    <p>暂无消息，发送第一条消息吧！</p>
                </div>
            </div>
            <div class="input-area">
                <input type="text" id="msgInput" placeholder="输入消息..." maxlength="500" autocomplete="off">
                <button onclick="sendMessage()">发送</button>
            </div>
        </div>
    </div>

    <script>
        var currentUser = "<%= user.getUsername() %>";
        var lastTimestamp = 0;
        var polling = true;
        var pollTimer = null;
        var pollActive = false;
        var sending = false;

        function formatTime(ts) {
            var d = new Date(ts);
            var h = d.getHours().toString().padStart(2, '0');
            var m = d.getMinutes().toString().padStart(2, '0');
            var s = d.getSeconds().toString().padStart(2, '0');
            return h + ':' + m + ':' + s;
        }

        function escapeHtml(text) {
            var div = document.createElement('div');
            div.appendChild(document.createTextNode(text));
            return div.innerHTML;
        }

        function addMessage(msg, isSelf) {
            var emptyHint = document.getElementById('emptyHint');
            if (emptyHint) emptyHint.style.display = 'none';

            var area = document.getElementById('messagesArea');
            var row = document.createElement('div');
            row.className = 'msg-row' + (isSelf ? ' self' : '');

            var initial = msg.nickname ? msg.nickname.charAt(0) : msg.username.charAt(0);
            row.innerHTML =
                '<div class="msg-avatar">' + escapeHtml(initial) + '</div>' +
                '<div class="msg-bubble">' +
                    '<div class="msg-sender">' + escapeHtml(msg.nickname || msg.username) + '</div>' +
                    '<div class="msg-text">' + escapeHtml(msg.content) + '</div>' +
                    '<div class="msg-time">' + formatTime(msg.timestamp) + '</div>' +
                '</div>';

            area.appendChild(row);
            area.scrollTop = area.scrollHeight;
        }

        function pollMessages() {
            if (!polling) return;
            if (pollActive) return;
            pollActive = true;

            var xhr = new XMLHttpRequest();
            xhr.timeout = 5000;
            xhr.open('GET', '<%= request.getContextPath() %>/chat?since=' + lastTimestamp, true);
            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4) {
                    pollActive = false;
                    if (xhr.status === 200) {
                        try {
                            var data = JSON.parse(xhr.responseText);
                            document.getElementById('onlineCount').textContent = data.onlineCount || 0;
                            if (data.messages) {
                                for (var i = 0; i < data.messages.length; i++) {
                                    var msg = data.messages[i];
                                    addMessage(msg, msg.username === currentUser);
                                    if (msg.timestamp > lastTimestamp) {
                                        lastTimestamp = msg.timestamp;
                                    }
                                }
                            }
                        } catch(e) {}
                    }
                    if (polling) {
                        pollTimer = setTimeout(pollMessages, 1000);
                    }
                }
            };
            xhr.ontimeout = function() { pollActive = false; if (polling) pollTimer = setTimeout(pollMessages, 1000); };
            xhr.onerror = function() { pollActive = false; if (polling) pollTimer = setTimeout(pollMessages, 1000); };
            xhr.send();
        }

        function sendMessage() {
            if (sending) return;
            var input = document.getElementById('msgInput');
            var content = input.value.trim();
            if (!content) return;
            input.value = '';
            sending = true;
            input.style.opacity = '0.5';

            var safetyTimer = setTimeout(function() {
                sending = false;
                input.style.opacity = '1';
                input.focus();
            }, 8000);

            var xhr = new XMLHttpRequest();
            xhr.timeout = 5000;
            xhr.open('POST', '<%= request.getContextPath() %>/chat', true);
            xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded;charset=UTF-8');
            xhr.onreadystatechange = function() {
                if (xhr.readyState === 4) {
                    clearTimeout(safetyTimer);
                    sending = false;
                    input.style.opacity = '1';
                    input.focus();
                    if (xhr.status === 200) {
                        try {
                            var resp = JSON.parse(xhr.responseText);
                            if (resp.error) {
                                alert(resp.error);
                            }
                        } catch(e) {}
                    }
                }
            };
            xhr.ontimeout = function() {
                clearTimeout(safetyTimer);
                sending = false;
                input.style.opacity = '1';
                input.focus();
                alert('发送超时，请重试');
            };
            xhr.onerror = function() {
                clearTimeout(safetyTimer);
                sending = false;
                input.style.opacity = '1';
                input.focus();
                alert('发送失败，请检查网络后重试');
            };
            xhr.send('content=' + encodeURIComponent(content));
        }

        document.getElementById('msgInput').addEventListener('keydown', function(e) {
            if (e.key === 'Enter') sendMessage();
        });

        window.addEventListener('beforeunload', function() {
            polling = false;
            if (pollTimer) clearTimeout(pollTimer);
        });

        pollMessages();
    </script>
</body>
</html>
