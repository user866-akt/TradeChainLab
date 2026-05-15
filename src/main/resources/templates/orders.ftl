<#include "layout.ftl">
<@layout title="Exchange">
    <style>
        .orders-page {
            padding: 40px 0;
        }

        .filters-bar {
            background: rgba(255, 255, 255, 0.05);
            backdrop-filter: blur(10px);
            border-radius: var(--border-radius-lg);
            padding: 24px;
            margin-bottom: 32px;
            display: flex;
            gap: 16px;
            align-items: flex-end;
            flex-wrap: wrap;
        }

        .filter-group {
            flex: 1;
            min-width: 180px;
        }

        .filter-group label {
            display: block;
            color: var(--text-secondary);
            font-size: 13px;
            margin-bottom: 6px;
            font-weight: 500;
        }

        .orders-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
            gap: 24px;
        }

        .order-card {
            background: rgba(255, 255, 255, 0.05);
            backdrop-filter: blur(10px);
            border-radius: var(--border-radius-lg);
            padding: 24px;
            border: 1px solid rgba(252, 163, 17, 0.1);
            transition: var(--transition);
            position: relative;
        }

        .order-card:hover {
            border-color: rgba(252, 163, 17, 0.3);
            transform: translateY(-2px);
            box-shadow: var(--shadow-md);
        }

        .order-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
        }

        .seller-info {
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .seller-avatar {
            width: 40px;
            height: 40px;
            background: var(--accent);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 600;
            color: var(--black);
            font-size: 16px;
        }

        .seller-name {
            color: var(--white);
            font-weight: 600;
        }

        .seller-since {
            font-size: 12px;
            color: var(--text-muted);
        }

        .order-rate {
            font-size: 13px;
            color: var(--text-secondary);
        }

        .order-body {
            margin-bottom: 20px;
        }

        .exchange-pair {
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 16px;
        }

        .currency-box {
            background: var(--background);
            border-radius: var(--border-radius-sm);
            padding: 12px 16px;
            flex: 1;
            text-align: center;
        }

        .currency-amount {
            font-size: 20px;
            font-weight: 700;
            color: var(--white);
        }

        .currency-code {
            font-size: 13px;
            color: var(--text-secondary);
            margin-top: 4px;
        }

        .exchange-arrow {
            font-size: 24px;
            color: var(--accent);
        }

        .order-comment {
            margin-bottom: 12px;
            padding: 10px 14px;
            background: rgba(252, 163, 17, 0.05);
            border-radius: 10px;
            border-left: 3px solid var(--accent);
        }

        .order-comment .comment-label {
            color: var(--text-muted);
            font-size: 11px;
            margin-bottom: 4px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }

        .order-comment .comment-text {
            color: var(--text-secondary);
            font-size: 13px;
            font-style: italic;
            line-height: 1.5;
            word-break: break-word;
        }

        .order-meta {
            display: flex;
            justify-content: space-between;
            font-size: 13px;
            color: var(--text-muted);
            margin-bottom: 8px;
        }

        .order-footer {
            display: flex;
            gap: 12px;
        }

        .order-footer .btn {
            flex: 1;
            text-align: center;
        }

        .empty-state {
            text-align: center;
            padding: 80px 20px;
        }

        .empty-state .icon {
            font-size: 64px;
            margin-bottom: 20px;
        }

        .badge-mine {
            position: absolute;
            top: 16px;
            right: 16px;
            background: rgba(252, 163, 17, 0.2);
            color: var(--accent);
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 11px;
            font-weight: 600;
            z-index: 1;
        }

        .rate-indicator {
            display: inline-block;
            padding: 2px 8px;
            border-radius: 8px;
            font-size: 11px;
            font-weight: 600;
        }

        .rate-good {
            background: rgba(46, 204, 113, 0.15);
            color: var(--success);
        }

        .rate-bad {
            background: rgba(231, 76, 60, 0.15);
            color: var(--danger);
        }
    </style>

    <div class="orders-page">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">Exchange</h1>
                        <p style="color: var(--text-secondary);">Browse and respond to trade offers</p>
                    </div>
                    <a href="/orders/new" class="btn btn-primary btn-large">+ Create Offer</a>
                </div>
            </div>

            <form class="filters-bar" method="get" action="/orders">
                <div class="filter-group">
                    <label>Sell Currency</label>
                    <select name="sellCurrency" class="form-control">
                        <option value="">All</option>
                        <#list currencies as c>
                            <option value="${c.code}" <#if selectedSell?? && selectedSell == c.code>selected</#if>>${c.code} - ${c.name}</option>
                        </#list>
                    </select>
                </div>

                <div class="filter-group">
                    <label>Buy Currency</label>
                    <select name="buyCurrency" class="form-control">
                        <option value="">All</option>
                        <#list currencies as c>
                            <option value="${c.code}" <#if selectedBuy?? && selectedBuy == c.code>selected</#if>>${c.code} - ${c.name}</option>
                        </#list>
                    </select>
                </div>

                <div class="filter-group" style="flex: 0 0 auto;">
                    <label>&nbsp;</label>
                    <button type="submit" class="btn btn-primary" style="width: 100%;">🔍 Filter</button>
                </div>

                <div class="filter-group" style="flex: 0 0 auto;">
                    <label>&nbsp;</label>
                    <a href="/orders" class="btn btn-outline" style="width: 100%;">✕ Clear</a>
                </div>
            </form>

            <#if success??>
                <div class="alert alert-success fade-in" style="margin-bottom: 24px;">
                    <span>✅</span>
                    <span>${success}</span>
                </div>
            </#if>
            <#if error??>
                <div class="alert alert-error fade-in" style="margin-bottom: 24px;">
                    <span>⚠️</span>
                    <span>${error}</span>
                </div>
            </#if>

            <!-- Orders Grid -->
            <#if orders?? && orders?has_content>
                <div class="orders-grid">
                    <#list orders as order>
                        <div class="order-card fade-in <#if user?? && order.seller.id == user.id>own-order</#if>">
                            <#if user?? && order.seller.id == user.id>
                                <span class="badge-mine">Your Order</span>
                            </#if>

                            <div class="order-header">
                                <div class="seller-info">
                                    <div class="seller-avatar">
                                        ${order.seller.username?substring(0,1)?upper_case}
                                    </div>
                                    <div>
                                        <div class="seller-name">
                                            ${order.seller.username?html}
                                            <#if user?? && order.seller.id == user.id>
                                                <span style="color: var(--accent); font-size: 13px; margin-left: 4px;">(You)</span>
                                            </#if>
                                        </div>
                                        <div class="seller-since">
                                            <#if order.seller.createdAt??>
                                                Since ${order.seller.createdAt.year}
                                            </#if>
                                        </div>
                                    </div>
                                </div>
                                <div class="order-rate">
                                    <#if order.sellAmount?? && order.buyAmount?? && order.sellAmount != 0>
                                        Rate: 1 ${order.sellCurrency.code} ≈ ${(order.buyAmount / order.sellAmount)?string("0.########")} ${order.buyCurrency.code}
                                    <#else>
                                        Rate: N/A
                                    </#if>
                                </div>
                            </div>

                            <div class="order-body">
                                <div class="exchange-pair">
                                    <div class="currency-box">
                                        <div class="currency-amount">${order.sellAmount}</div>
                                        <div class="currency-code">
                                            <#if order.sellCurrency.iconUrl??>
                                                <img src="${order.sellCurrency.iconUrl}" alt="${order.sellCurrency.code}" style="width: 16px; height: 16px; vertical-align: middle; margin-right: 4px;">
                                            </#if>
                                            ${order.sellCurrency.code}
                                        </div>
                                    </div>
                                    <div class="exchange-arrow">→</div>
                                    <div class="currency-box">
                                        <div class="currency-amount">${order.buyAmount?string("0.########")}</div>
                                        <div class="currency-code">
                                            <#if order.buyCurrency.iconUrl??>
                                                <img src="${order.buyCurrency.iconUrl}" alt="${order.buyCurrency.code}" style="width: 16px; height: 16px; vertical-align: middle; margin-right: 4px;">
                                            </#if>
                                            ${order.buyCurrency.code}
                                        </div>
                                    </div>
                                </div>

                                <#if order.comment?? && order.comment != "">
                                    <div class="order-comment">
                                        <div class="comment-label">💬 Seller's comment</div>
                                        <div class="comment-text">"${order.comment?html}"</div>
                                    </div>
                                </#if>

                                <div class="order-meta">
                                    <span>🕒 <@formatDateTime order.createdAt /></span>
                                    <span>📊 Status:
                                        <#switch order.status>
                                            <#case "ACTIVE">
                                                <span style="color: var(--success); font-weight: 600;">Active</span>
                                                <#break>
                                            <#case "IN_DEAL">
                                                <span style="color: var(--warning); font-weight: 600;">In Deal</span>
                                                <#break>
                                            <#case "FILLED">
                                                <span style="color: var(--info); font-weight: 600;">✓ Filled</span>
                                                <#break>
                                            <#case "CANCELLED">
                                                <span style="color: var(--danger); font-weight: 600;">Cancelled</span>
                                                <#break>
                                            <#case "EXPIRED">
                                                <span style="color: var(--text-muted); font-weight: 600;">Expired</span>
                                                <#break>
                                            <#default>
                                                <span>${order.status}</span>
                                        </#switch>
                                    </span>
                                </div>
                            </div>

                            <div class="order-footer">
                                <#if user?? && order.seller.id == user.id>
                                    <a href="/orders/${order.id}" class="btn btn-secondary" style="flex: 1;">View Details</a>
                                    <form action="/orders/${order.id}/cancel" method="post" style="flex: 1;">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        <button type="submit" class="btn btn-outline"
                                                style="width: 100%; color: var(--danger); border-color: var(--danger);">
                                            Cancel
                                        </button>
                                    </form>
                                <#elseif user??>
                                    <form action="/deals/respond/${order.id}" method="post" style="flex: 1;">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                        <button type="submit" class="btn btn-primary" style="width: 100%;">
                                            🔄 Exchange Now
                                        </button>
                                    </form>
                                    <a href="/orders/${order.id}" class="btn btn-outline" style="flex: 1;">Details</a>
                                <#else>
                                    <a href="/login" class="btn btn-primary" style="flex: 1;">Sign In to Trade</a>
                                    <a href="/orders/${order.id}" class="btn btn-outline" style="flex: 1;">Details</a>
                                </#if>
                            </div>
                        </div>
                    </#list>
                </div>
            <#else>
                <div class="card empty-state">
                    <div class="icon">📋</div>
                    <h2 style="color: var(--white); margin-bottom: 12px;">No orders found</h2>
                    <p style="color: var(--text-secondary); margin-bottom: 24px;">
                        <#if selectedSell?? || selectedBuy??>
                            No orders match your filters. Try different currencies.
                        <#else>
                            There are no active orders at the moment. Be the first to create one!
                        </#if>
                    </p>
                    <a href="/orders/new" class="btn btn-primary btn-large">+ Create Offer</a>
                </div>
            </#if>
        </div>
    </div>

    <script>
        let autoRefresh = true;

        document.addEventListener('DOMContentLoaded', function() {
            if (autoRefresh) {
                setInterval(function() {
                    const filters = new URLSearchParams(window.location.search).toString();
                    fetch('/orders' + (filters ? '?' + filters : ''))
                        .then(response => response.text())
                        .catch(() => {});
                }, 30000);
            }
        });
    </script>
</@layout>