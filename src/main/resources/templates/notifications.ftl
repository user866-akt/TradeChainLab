<#include "layout.ftl">
<@layout title="Notifications">
    <style>
        .notifications-page {
            padding: 40px 0;
            max-width: 800px;
            margin: 0 auto;
        }

        .notification-date-group {
            margin-bottom: 32px;
        }

        .date-label {
            color: var(--text-secondary);
            font-size: 14px;
            font-weight: 600;
            margin-bottom: 12px;
            padding-left: 4px;
        }

        .notification-item-full {
            display: flex;
            gap: 16px;
            padding: 20px;
            background: rgba(255, 255, 255, 0.03);
            border-radius: 12px;
            margin-bottom: 8px;
            transition: background 0.2s;
            cursor: pointer;
            position: relative;
        }

        .notification-item-full:hover {
            background: rgba(255, 255, 255, 0.06);
        }

        .notification-item-full.unread {
            background: rgba(252, 163, 17, 0.05);
            border-left: 3px solid var(--accent);
        }

        .notification-item-full .notif-icon-large {
            font-size: 32px;
            flex-shrink: 0;
            width: 48px;
            text-align: center;
        }

        .notification-item-full .notif-body {
            flex: 1;
        }

        .notification-item-full .notif-title {
            color: var(--white);
            font-weight: 600;
            font-size: 16px;
            margin-bottom: 6px;
        }

        .notification-item-full .notif-message {
            color: var(--text-secondary);
            font-size: 14px;
            line-height: 1.5;
        }

        .notification-item-full .notif-meta {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 12px;
        }

        .notification-item-full .notif-time {
            color: var(--text-muted);
            font-size: 12px;
        }

        .notification-item-full .notif-actions {
            display: flex;
            gap: 8px;
        }

        .notif-delete-btn {
            background: none;
            border: none;
            color: var(--text-muted);
            cursor: pointer;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 16px;
        }

        .notif-delete-btn:hover {
            color: var(--danger);
            background: rgba(231, 76, 60, 0.1);
        }

        .empty-state {
            text-align: center;
            padding: 80px 20px;
        }

        .filter-bar {
            display: flex;
            gap: 12px;
            margin-bottom: 24px;
        }

        .filter-btn {
            padding: 8px 16px;
            border-radius: 20px;
            border: 1px solid rgba(252, 163, 17, 0.2);
            background: transparent;
            color: var(--text-secondary);
            cursor: pointer;
            font-size: 14px;
            transition: all 0.2s;
        }

        .filter-btn:hover {
            border-color: var(--accent);
            color: var(--accent);
        }

        .filter-btn.active {
            background: var(--accent);
            color: var(--black);
            border-color: var(--accent);
        }
    </style>

    <div class="notifications-page">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 4px;">
                            Notifications
                        </h1>
                        <p style="color: var(--text-secondary);">
                            <span id="totalCount">${notifications?size}</span> total ·
                            <span style="color: var(--accent);">${unreadCount}</span> unread
                        </p>
                    </div>
                    <#if unreadCount gt 0>
                        <button onclick="markAllAsRead()" class="btn btn-outline">
                            ✓ Mark all as read
                        </button>
                    </#if>
                </div>
            </div>

            <div class="filter-bar">
                <button class="filter-btn active" onclick="filterNotifications('all')">All</button>
                <button class="filter-btn" onclick="filterNotifications('unread')">Unread</button>
            </div>

            <div id="notificationsContainer">
                <#if notifications?? && notifications?has_content>
                <#assign currentDate = "">
                <#list notifications as notification>
                <#assign notifDate = notification.createdAt.toLocalDate()>
                <#assign dateLabel = "">
                <#if notifDate == today>
                    <#assign dateLabel = "Today">
                <#elseif notifDate == yesterday>
                    <#assign dateLabel = "Yesterday">
                <#else>
                    <#assign dateLabel = notifDate>
                </#if>

                <#if currentDate != dateLabel>
                <#if currentDate != "">
            </div>
            </#if>
            <div class="notification-date-group">
                <div class="date-label">${dateLabel}</div>
                <#assign currentDate = dateLabel>
                </#if>

                <#assign isReadBool = notification.isRead()>
                <div class="notification-item-full<#if !isReadBool> unread</#if>"
                     data-read="${isReadBool?c}">
                    <div class="notif-icon-large">
                        <#switch notification.type>
                            <#case "DEAL_CREATED">🤝<#break>
                            <#case "DEAL_COMPLETED">🎉<#break>
                            <#case "DEAL_CANCELLED">❌<#break>
                            <#case "PAYMENT_CONFIRMED">✅<#break>
                            <#case "RECEIPT_CONFIRMED">✅<#break>
                            <#case "DISPUTE_OPENED">🚨<#break>
                            <#case "DISPUTE_RESOLVED">⚖️<#break>
                            <#case "DEPOSIT_CONFIRMED">💰<#break>
                            <#case "ORDER_RESPONDED">📥<#break>
                            <#case "SYSTEM_ALERT">📢<#break>
                            <#default>📬
                        </#switch>
                    </div>
                    <div class="notif-body">
                        <div class="notif-title">
                            ${notification.title}
                            <#if !isReadBool>
                                <span class="badge badge-warning" style="margin-left: 8px; font-size: 10px;">NEW</span>
                            </#if>
                        </div>
                        <div class="notif-message">${notification.message}</div>
                        <div class="notif-meta">
                                <span class="notif-time">
                                    <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                    ${notification.createdAt.hour?string("00")}:${notification.createdAt.minute?string("00")} ·
                                    ${months[notification.createdAt.monthValue - 1]} ${notification.createdAt.dayOfMonth}
                                </span>
                            <div class="notif-actions">
                                <#if !isReadBool>
                                    <button onclick="markAsRead(${notification.id})"
                                            class="btn-small btn-outline">Mark read</button>
                                </#if>
                                <button onclick="deleteNotification(${notification.id})"
                                        class="notif-delete-btn" title="Delete">🗑</button>
                            </div>
                        </div>
                    </div>
                </div>
                </#list>
            </div>
            <#else>
                <div class="empty-state">
                    <div style="font-size: 64px;">🔔</div>
                    <h3 style="color: var(--white); margin: 16px 0;">No notifications yet</h3>
                    <p style="color: var(--text-secondary);">
                        You'll see notifications about deals, deposits, and account activity here.
                    </p>
                </div>
            </#if>
        </div>
    </div>
    </div>

    <script>
        async function markAsRead(id) {
            try {
                await fetch('/notifications/' + id + '/read', { method: 'POST' });
                location.reload();
            } catch (error) {
                console.error('Error:', error);
            }
        }

        async function markAllAsRead() {
            try {
                await fetch('/notifications/read-all', { method: 'POST' });
                location.reload();
            } catch (error) {
                console.error('Error:', error);
            }
        }

        async function deleteNotification(id) {
            if (!confirm('Delete this notification?')) return;
            try {
                await fetch('/notifications/' + id, { method: 'DELETE' });
                location.reload();
            } catch (error) {
                console.error('Error:', error);
            }
        }

        function filterNotifications(filter) {
            document.querySelectorAll('.filter-btn').forEach(btn => btn.classList.remove('active'));
            event.target.classList.add('active');

            const items = document.querySelectorAll('.notification-item-full');
            items.forEach(item => {
                if (filter === 'all') {
                    item.style.display = 'flex';
                } else if (filter === 'unread') {
                    item.style.display = item.dataset.read === 'false' ? 'flex' : 'none';
                }
            });
        }
    </script>
</@layout>