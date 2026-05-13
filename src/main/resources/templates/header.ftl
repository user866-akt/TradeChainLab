<nav class="navbar">
    <div class="nav-container">
        <div class="nav-brand">
            <span class="brand-icon">₿</span>
            <span class="brand-text">TradeChainLab</span>
        </div>
        <div class="nav-links">
            <a href="/" class="nav-link <#if active?? && active == 'home'>active</#if>">Home</a>
            <#if user?? && user.username??>
                <a href="/dashboard" class="nav-link <#if active?? && active == 'dashboard'>active</#if>">Dashboard</a>
                <a href="/wallets" class="nav-link <#if active?? && active == 'wallets'>active</#if>">Wallets</a>
                <a href="/orders" class="nav-link <#if active?? && active == 'orders'>active</#if>">Exchange</a>
                <a href="/deals" class="nav-link <#if active?? && active == 'deals'>active</#if>">Deals</a>
                <#if user.admin?? && user.admin>
                    <a href="/admin" class="nav-link <#if active?? && active?starts_with('admin')>active</#if>">Admin</a>
                </#if>
                <a href="/chart" class="nav-link <#if active?? && active == 'chart'>active</#if>">Chart</a>
                <a href="/history" class="nav-link <#if active?? && active == 'history'>active</#if>">History</a>
            </#if>
        </div>
        <div class="nav-buttons" style="display: flex; align-items: center; gap: 12px;">
            <#if user?? && user.username??>
                <div class="notification-bell" style="position: relative; cursor: pointer;" onclick="toggleNotificationPanel()">
                    <span style="font-size: 22px;">🔔</span>
                    <span id="notification-badge" class="badge badge-warning"
                          style="position: absolute; top: -8px; right: -8px; font-size: 10px; padding: 2px 6px; display: none;">
                        0
                    </span>
                </div>

                <div id="notificationPanel" class="notification-panel" style="display: none;">
                    <div class="notification-panel-header">
                        <h4>Notifications</h4>
                        <button onclick="markAllAsRead()" class="btn-small btn-outline">Mark all read</button>
                    </div>
                    <div id="notificationList" class="notification-panel-body">
                        <div style="text-align: center; padding: 20px;">Loading...</div>
                    </div>
                    <div class="notification-panel-footer">
                        <a href="/notifications">View All →</a>
                    </div>
                </div>

                <div class="user-menu" style="display: flex; align-items: center; gap: 16px;">
                    <a href="/profile" style="display: flex; align-items: center; gap: 8px; text-decoration: none;">
                        <span style="font-size: 20px;">👤</span>
                        <span style="color: var(--white); font-weight: 500;">${user.username}</span>
                    </a>
                    <form action="/logout" method="post" style="margin: 0;">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        <button type="submit" class="btn-outline" style="padding: 10px 20px; font-size: 14px; cursor: pointer; background: transparent; color: var(--white); border: 2px solid var(--accent); border-radius: 40px; font-weight: 600; transition: var(--transition);">Logout</button>
                    </form>
                </div>
            <#else>
                <a href="/login" style="padding: 10px 20px; font-size: 14px; cursor: pointer; background: transparent; color: var(--white); border: 2px solid var(--accent); border-radius: 40px; font-weight: 600; text-decoration: none; transition: var(--transition);">Sign In</a>
                <a href="/login?register" style="padding: 10px 20px; font-size: 14px; cursor: pointer; background: var(--accent); color: var(--black); border: 2px solid var(--accent); border-radius: 40px; font-weight: 600; text-decoration: none; transition: var(--transition); box-shadow: 0 4px 12px rgba(252, 163, 17, 0.3);">Get Started</a>
            </#if>
        </div>
    </div>
</nav>

<#if user?? && user.username??>
    <style>
        .notification-bell {
            transition: transform 0.2s;
        }

        .notification-bell:hover {
            transform: scale(1.1);
        }

        .notification-panel {
            position: absolute;
            top: 60px;
            right: 20px;
            width: 380px;
            max-height: 500px;
            background: #1a2235;
            border: 1px solid rgba(252, 163, 17, 0.3);
            border-radius: 16px;
            box-shadow: 0 8px 32px rgba(0, 0, 0, 0.5);
            z-index: 1000;
            overflow: hidden;
        }

        .notification-panel-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16px 20px;
            background: rgba(252, 163, 17, 0.1);
            border-bottom: 1px solid rgba(252, 163, 17, 0.2);
        }

        .notification-panel-header h4 {
            color: var(--white);
            margin: 0;
        }

        .notification-panel-body {
            max-height: 380px;
            overflow-y: auto;
        }

        .notification-item {
            padding: 12px 20px;
            border-bottom: 1px solid rgba(255, 255, 255, 0.05);
            cursor: pointer;
            transition: background 0.2s;
            display: flex;
            gap: 12px;
            align-items: flex-start;
        }

        .notification-item:hover {
            background: rgba(252, 163, 17, 0.05);
        }

        .notification-item.unread {
            background: rgba(252, 163, 17, 0.03);
            border-left: 3px solid var(--accent);
        }

        .notification-item .notif-icon {
            font-size: 20px;
            flex-shrink: 0;
            margin-top: 2px;
        }

        .notification-item .notif-content {
            flex: 1;
            min-width: 0;
        }

        .notification-item .notif-title {
            color: var(--white);
            font-weight: 600;
            font-size: 14px;
            margin-bottom: 4px;
        }

        .notification-item .notif-message {
            color: var(--text-secondary);
            font-size: 13px;
            line-height: 1.4;
        }

        .notification-item .notif-time {
            color: var(--text-muted);
            font-size: 11px;
            margin-top: 4px;
        }

        .notification-panel-footer {
            padding: 12px 20px;
            text-align: center;
            border-top: 1px solid rgba(255, 255, 255, 0.1);
        }

        .notification-panel-footer a {
            color: var(--accent);
            text-decoration: none;
            font-weight: 600;
            font-size: 14px;
        }

        .notification-empty {
            text-align: center;
            padding: 40px 20px;
            color: var(--text-secondary);
        }
    </style>

    <script>
        let notificationPollInterval;

        function toggleNotificationPanel() {
            const panel = document.getElementById('notificationPanel');
            if (panel.style.display === 'none') {
                panel.style.display = 'block';
                loadNotifications();
                startPolling();
            } else {
                panel.style.display = 'none';
                stopPolling();
            }
        }

        function startPolling() {
            notificationPollInterval = setInterval(loadNotifications, 30000);
        }

        function stopPolling() {
            if (notificationPollInterval) {
                clearInterval(notificationPollInterval);
            }
        }

        async function loadNotifications() {
            try {
                const response = await fetch('/notifications/api/unread-count');
                if (!response.ok) return;

                const data = await response.json();
                updateBadge(data.count);
                renderNotificationList(data.latest);
            } catch (error) {
                document.getElementById('notificationList').innerHTML = '<div class="notification-empty">Failed to load notifications</div>';
            }
        }

        function updateBadge(count) {
            const badge = document.getElementById('notification-badge');
            if (count > 0) {
                badge.style.display = 'block';
                badge.textContent = count > 99 ? '99+' : count;
            } else {
                badge.style.display = 'none';
            }
        }

        function renderNotificationList(notifications) {
            const list = document.getElementById('notificationList');

            if (!notifications || notifications.length === 0) {
                list.innerHTML = '<div class="notification-empty">No notifications yet 🔔</div>';
                return;
            }

            list.innerHTML = '';

            notifications.forEach(function(n) {
                var div = document.createElement('div');
                div.className = n.isRead ? 'notification-item' : 'notification-item unread';
                div.setAttribute('onclick', 'markAsRead(' + n.id + ')');

                div.innerHTML =
                    '<span class="notif-icon">' + getNotificationIcon(n.type) + '</span>' +
                    '<div class="notif-content">' +
                    '<div class="notif-title">' + escapeHtml(n.title) + '</div>' +
                    '<div class="notif-message">' + escapeHtml(n.message) + '</div>' +
                    '<div class="notif-time">' + timeAgo(n.createdAt) + '</div>' +
                    '</div>';

                list.appendChild(div);
            });
        }

        function escapeHtml(text) {
            var div = document.createElement('div');
            div.textContent = text;
            return div.innerHTML;
        }

        function getNotificationIcon(type) {
            const icons = {
                'DEAL_CREATED': '🤝',
                'DEAL_COMPLETED': '🎉',
                'DEAL_CANCELLED': '❌',
                'PAYMENT_CONFIRMED': '✅',
                'RECEIPT_CONFIRMED': '✅',
                'DISPUTE_OPENED': '🚨',
                'DISPUTE_RESOLVED': '⚖️',
                'DEPOSIT_CONFIRMED': '💰',
                'ORDER_RESPONDED': '📥',
                'SYSTEM_ALERT': '📢'
            };
            return icons[type] || '📬';
        }

        function timeAgo(dateString) {
            const now = new Date();
            const date = new Date(dateString);
            const seconds = Math.floor((now - date) / 1000);

            if (seconds < 60) return 'just now';
            if (seconds < 3600) return Math.floor(seconds / 60) + 'm ago';
            if (seconds < 86400) return Math.floor(seconds / 3600) + 'h ago';
            if (seconds < 604800) return Math.floor(seconds / 86400) + 'd ago';
            return date.toLocaleDateString();
        }

        async function markAsRead(notificationId) {
            try {
                await fetch('/notifications/' + notificationId + '/read', { method: 'POST' });
                loadNotifications();
            } catch (error) {
                console.error('Failed to mark as read:', error);
            }
        }

        async function markAllAsRead() {
            try {
                await fetch('/notifications/read-all', { method: 'POST' });
                loadNotifications();
            } catch (error) {
                console.error('Failed to mark all as read:', error);
            }
        }
        document.addEventListener('click', function(event) {
            const panel = document.getElementById('notificationPanel');
            const bell = document.querySelector('.notification-bell');

            if (panel && bell && !bell.contains(event.target) && !panel.contains(event.target)) {
                panel.style.display = 'none';
                stopPolling();
            }
        });
        document.addEventListener('DOMContentLoaded', function() {
            fetch('/notifications/api/unread-count')
                .then(response => response.json())
                .then(data => updateBadge(data.count))
                .catch(() => {});
        });
    </script>
</#if>