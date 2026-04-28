<#include "layout.ftl">
<@layout title="Order Details">
    <style>
        .order-detail-page {
            padding: 40px 0;
            max-width: 700px;
            margin: 0 auto;
        }

        .detail-header {
            margin-bottom: 32px;
        }

        .seller-card {
            display: flex;
            align-items: center;
            gap: 16px;
            padding: 20px;
            background: var(--background);
            border-radius: var(--border-radius-sm);
            margin-bottom: 24px;
        }

        .seller-avatar-large {
            width: 56px;
            height: 56px;
            background: var(--accent);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 700;
            color: var(--black);
            font-size: 22px;
        }

        .exchange-pair-large {
            display: flex;
            align-items: center;
            gap: 20px;
            margin-bottom: 24px;
        }

        .currency-box-large {
            background: var(--background);
            border-radius: var(--border-radius-md);
            padding: 24px;
            flex: 1;
            text-align: center;
            border: 1px solid rgba(252, 163, 17, 0.2);
        }

        .amount-large {
            font-size: 32px;
            font-weight: 800;
            color: var(--white);
        }

        .code-large {
            font-size: 16px;
            color: var(--text-secondary);
            margin-top: 8px;
        }

        .arrow-large {
            font-size: 36px;
            color: var(--accent);
        }

        .info-row {
            display: flex;
            justify-content: space-between;
            padding: 12px 0;
            border-bottom: 1px solid rgba(229, 229, 229, 0.1);
        }

        .info-label {
            color: var(--text-secondary);
        }

        .info-value {
            color: var(--white);
            font-weight: 600;
        }

        .status-badge-large {
            display: inline-block;
            padding: 6px 16px;
            border-radius: 20px;
            font-weight: 600;
            font-size: 13px;
        }

        .status-active {
            background: rgba(46, 204, 113, 0.15);
            color: var(--success);
        }

        .status-in-deal {
            background: rgba(252, 163, 17, 0.15);
            color: var(--accent);
        }

        .status-closed {
            background: rgba(229, 229, 229, 0.1);
            color: var(--text-muted);
        }
    </style>

    <div class="order-detail-page">
        <div class="container">
            <div class="card">
                <div class="detail-header">
                    <div style="display: flex; justify-content: space-between; align-items: center;">
                        <h1 style="color: var(--white);">Order #${order.id}</h1>
                        <span class="status-badge-large status-${order.status?lower_case?replace("_", "-")}">
                            ${order.status}
                        </span>
                    </div>
                </div>

                <div class="seller-card">
                    <div class="seller-avatar-large">
                        ${order.seller.username?substring(0,1)?upper_case}
                    </div>
                    <div>
                        <div style="color: var(--white); font-weight: 600; font-size: 18px;">
                            ${order.seller.username}
                        </div>
                        <div style="color: var(--text-secondary); font-size: 13px;">
                            <#if order.seller.createdAt??>
                                Member since ${order.seller.createdAt.year}
                            </#if>
                        </div>
                    </div>
                </div>

                <div class="exchange-pair-large">
                    <div class="currency-box-large">
                        <div class="amount-large">${order.sellAmount}</div>
                        <div class="code-large">${order.sellCurrency.code}</div>
                        <div style="color: var(--text-secondary); font-size: 12px; margin-top: 4px;">
                            ${order.sellCurrency.name}
                        </div>
                    </div>
                    <div class="arrow-large">→</div>
                    <div class="currency-box-large">
                        <div class="amount-large">${order.buyAmount?string("0.########")}</div>
                        <div class="code-large">${order.buyCurrency.code}</div>
                        <div style="color: var(--text-secondary); font-size: 12px; margin-top: 4px;">
                            ${order.buyCurrency.name}
                        </div>
                    </div>
                </div>

                <div style="margin: 32px 0;">
                    <h3 style="color: var(--white); margin-bottom: 16px;">Order Details</h3>

                    <div class="info-row">
                        <span class="info-label">Exchange Rate</span>
                        <span class="info-value">
                            1 ${order.sellCurrency.code} ≈ ${(order.buyAmount / order.sellAmount)?string("0.########")} ${order.buyCurrency.code}
                        </span>
                    </div>

                    <div class="info-row">
                        <span class="info-label">Created</span>
                        <span class="info-value">
                            <#if order.createdAt??>
                                ${order.createdAt}
                            </#if>
                        </span>
                    </div>

                    <#if order.expiresAt??>
                        <div class="info-row">
                            <span class="info-label">Expires</span>
                            <span class="info-value">${order.expiresAt}</span>
                        </div>
                    </#if>

                    <#if order.comment?? && order.comment != "">
                        <div class="info-row" style="flex-direction: column; gap: 8px;">
                            <span class="info-label">Comment</span>
                            <span class="info-value" style="font-style: italic;">"${order.comment}"</span>
                        </div>
                    </#if>
                </div>

                <div style="display: flex; gap: 16px;">
                    <a href="/orders" class="btn btn-outline">← Back to Orders</a>

                    <#if user?? && order.seller.id == user.id && order.active>
                        <form action="/orders/${order.id}/cancel" method="post" style="flex: 1;">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-outline" style="width: 100%; color: var(--danger); border-color: var(--danger);">
                                Cancel Order
                            </button>
                        </form>
                    </#if>

                    <#if user?? && order.seller.id != user.id && order.active>
                        <form action="/deals/respond/${order.id}" method="post" style="flex: 1;">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-primary" style="width: 100%;">
                                🔄 Exchange Now
                            </button>
                        </form>
                    </#if>
                </div>
            </div>
        </div>
    </div>
</@layout>