<#include "layout.ftl">
<@layout title="Deal #${deal.id}">
    <style>
        .deal-page {
            padding: 40px 0;
            max-width: 800px;
            margin: 0 auto;
        }

        .progress-bar-container {
            margin-bottom: 32px;
        }

        .progress-steps {
            display: flex;
            justify-content: space-between;
            position: relative;
            margin-bottom: 40px;
        }

        .progress-steps::before {
            content: '';
            position: absolute;
            top: 18px;
            left: 10%;
            right: 10%;
            height: 4px;
            background: rgba(255, 255, 255, 0.1);
            z-index: 0;
        }

        .progress-fill {
            position: absolute;
            top: 18px;
            left: 10%;
            height: 4px;
            background: var(--accent);
            z-index: 0;
            transition: width 0.5s ease;
        }

        .step {
            display: flex;
            flex-direction: column;
            align-items: center;
            position: relative;
            z-index: 1;
            flex: 1;
        }

        .step-circle {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            background: rgba(255, 255, 255, 0.1);
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 700;
            margin-bottom: 8px;
            border: 2px solid rgba(255, 255, 255, 0.1);
            transition: var(--transition);
        }

        .step.active .step-circle {
            background: var(--accent);
            border-color: var(--accent);
            color: var(--black);
        }

        .step.completed .step-circle {
            background: var(--success);
            border-color: var(--success);
            color: var(--white);
        }

        .step-label {
            font-size: 12px;
            color: var(--text-muted);
            text-align: center;
        }

        .step.active .step-label {
            color: var(--accent);
            font-weight: 600;
        }

        .step.completed .step-label {
            color: var(--success);
        }

        .participants-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 24px;
            margin-bottom: 32px;
        }

        .participant-card {
            background: var(--background);
            border-radius: var(--border-radius-md);
            padding: 24px;
            text-align: center;
            border: 1px solid rgba(252, 163, 17, 0.1);
        }

        .participant-card.current-user {
            border-color: var(--accent);
        }

        .participant-avatar {
            width: 64px;
            height: 64px;
            border-radius: 50%;
            margin: 0 auto 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 28px;
            font-weight: 700;
        }

        .seller-avatar {
            background: linear-gradient(135deg, #667eea, #764ba2);
            color: white;
        }

        .buyer-avatar {
            background: linear-gradient(135deg, var(--accent), #e8950f);
            color: var(--black);
        }

        .participant-role {
            font-size: 12px;
            text-transform: uppercase;
            letter-spacing: 1px;
            color: var(--text-muted);
            margin-bottom: 4px;
        }

        .participant-name {
            font-weight: 600;
            color: var(--white);
            font-size: 16px;
            margin-bottom: 12px;
        }

        .participant-status {
            display: inline-block;
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 600;
        }

        .status-confirmed {
            background: rgba(46, 204, 113, 0.15);
            color: var(--success);
        }

        .status-pending {
            background: rgba(252, 163, 17, 0.15);
            color: var(--accent);
        }

        .exchange-summary {
            background: var(--background);
            border-radius: var(--border-radius-md);
            padding: 24px;
            margin-bottom: 32px;
        }

        .exchange-detail {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 16px;
            font-size: 20px;
            font-weight: 600;
            color: var(--white);
        }

        .deal-actions {
            display: flex;
            gap: 16px;
            justify-content: center;
        }
    </style>

    <div class="deal-page">
        <div class="container">
            <div class="card">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 32px;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 4px;">Deal #${deal.id}</h1>
                        <p style="color: var(--text-secondary);">
                            From Order #${deal.order.id}
                        </p>
                    </div>
                    <span class="badge badge-info" style="font-size: 14px;">
                        ${deal.status}
                    </span>
                </div>

                <#if success??>
                    <div class="alert alert-success fade-in" style="margin-bottom: 24px;">
                        <span>✅</span>
                        <span>${success?html}</span>
                    </div>
                </#if>
                <#if error??>
                    <div class="alert alert-error fade-in" style="margin-bottom: 24px;">
                        <span>⚠️</span>
                        <span>${error?html}</span>
                    </div>
                </#if>

                <div class="progress-bar-container">
                    <div class="progress-steps">
                        <#assign progressPercent = 0>
                        <#if deal.status == "AWAITING_PARTIES" || deal.status == "AWAITING_BUYER" || deal.status == "AWAITING_SELLER">
                            <#assign progressPercent = 25>
                        <#elseif deal.status == "READY_FOR_EXCHANGE">
                            <#assign progressPercent = 55>
                        <#elseif deal.status == "COMPLETED">
                            <#assign progressPercent = 100>
                        <#elseif deal.status == "DISPUTED">
                            <#assign progressPercent = 40>
                        </#if>

                        <div class="progress-fill" style="width: calc(${progressPercent}% - 20%);"></div>

                        <div class="step <#if deal.sellerFundsBlocked && deal.buyerFundsBlocked>completed<#else>active</#if>">
                            <div class="step-circle">
                                <#if deal.sellerFundsBlocked && deal.buyerFundsBlocked>✓<#else>1</#if>
                            </div>
                            <div class="step-label">Funds<br>Blocked</div>
                        </div>

                        <div class="step <#if deal.bothConfirmed()>completed<#elseif deal.sellerFundsBlocked && deal.buyerFundsBlocked>active</#if>">
                            <div class="step-circle">
                                <#if deal.bothConfirmed()>✓<#else>2</#if>
                            </div>
                            <div class="step-label">Both<br>Confirmed</div>
                        </div>

                        <div class="step <#if deal.completed>completed<#elseif deal.readyForExchange>active</#if>">
                            <div class="step-circle">
                                <#if deal.completed>✓<#else>3</#if>
                            </div>
                            <div class="step-label">Exchange<br>Complete</div>
                        </div>
                    </div>
                </div>

                <div class="participants-grid">
                    <div class="participant-card <#if isSeller>current-user</#if>">
                        <div class="participant-avatar seller-avatar">
                            ${deal.seller.username?substring(0,1)?upper_case}
                        </div>
                        <div class="participant-role">Seller</div>
                        <div class="participant-name">${deal.seller.username} <#if isSeller>(You)</#if></div>
                        <div style="color: var(--text-secondary); margin-bottom: 12px;">
                            Sells ${deal.sellAmount} ${deal.sellCurrency.code}
                        </div>
                        <span class="participant-status status-${deal.sellerConfirmed?string('confirmed', 'pending')}">
                            <#if deal.sellerConfirmed>✓ Confirmed<#else>⏳ Pending</#if>
                        </span>
                    </div>

                    <div class="participant-card <#if isBuyer>current-user</#if>">
                        <div class="participant-avatar buyer-avatar">
                            ${deal.buyer.username?substring(0,1)?upper_case}
                        </div>
                        <div class="participant-role">Buyer</div>
                        <div class="participant-name">${deal.buyer.username} <#if isBuyer>(You)</#if></div>
                        <div style="color: var(--text-secondary); margin-bottom: 12px;">
                            Pays ${deal.buyAmount?string("0.########")} ${deal.buyCurrency.code}
                        </div>
                        <span class="participant-status status-${deal.buyerConfirmed?string('confirmed', 'pending')}">
                            <#if deal.buyerConfirmed>✓ Confirmed<#else>⏳ Pending</#if>
                        </span>
                    </div>
                </div>

                <div class="exchange-summary">
                    <h3 style="color: var(--white); margin-bottom: 16px; text-align: center;">Exchange Summary</h3>
                    <div class="exchange-detail">
                        <span>${deal.sellAmount} ${deal.sellCurrency.code}</span>
                        <span style="color: var(--accent);">⟷</span>
                        <span>${deal.buyAmount?string("0.########")} ${deal.buyCurrency.code}</span>
                    </div>
                    <div style="text-align: center; margin-top: 8px; color: var(--text-secondary); font-size: 14px;">
                        Rate: 1 ${deal.sellCurrency.code} ≈ ${(deal.buyAmount / deal.sellAmount)?string("0.########")} ${deal.buyCurrency.code}
                    </div>
                </div>

                <div style="margin-bottom: 32px;">
                    <div class="info-row">
                        <span class="info-label">Created</span>
                        <span class="info-value">
                            <@formatDateTime deal.createdAt />
                        </span>
                    </div>
                    <#if deal.exchangedAt??>
                        <div class="info-row">
                            <span class="info-label">Exchanged</span>
                            <span class="info-value"><@formatDateTime deal.exchangedAt /></span>
                        </div>
                    </#if>
                    <#if deal.closedAt??>
                        <div class="info-row">
                            <span class="info-label">Closed</span>
                            <span class="info-value"><@formatDateTime deal.closedAt /></span>
                        </div>
                    </#if>
                </div>

                <#if !deal.completed && !deal.disputed && !deal.cancelled>
                    <div class="deal-actions">
                        <#if canConfirm>
                            <form action="/deals/${deal.id}/confirm" method="post">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                <button type="submit" class="btn btn-primary btn-large">
                                    ✓ Confirm My Part
                                </button>
                            </form>
                        </#if>

                        <#if isBuyer || isSeller>
                            <button onclick="openDispute()" class="btn btn-outline"
                                    style="color: var(--danger); border-color: var(--danger);">
                                🚨 Open Dispute
                            </button>
                        </#if>
                    </div>
                </#if>

                <#if deal.disputed>
                    <div style="text-align: center; padding: 20px;">
                        <span style="font-size: 48px;">🚨</span>
                        <h3 style="color: var(--danger); margin-top: 12px;">Deal is under review</h3>
                        <p style="color: var(--text-secondary); margin-top: 8px;">An admin is reviewing this dispute. Please wait for resolution.</p>
                    </div>
                </#if>

                <#if deal.completed>
                    <div style="text-align: center; padding: 20px;">
                        <span style="font-size: 48px;">🎉</span>
                        <h3 style="color: var(--success); margin-top: 12px;">Deal Completed Successfully!</h3>
                    </div>
                </#if>

                <#if deal.cancelled>
                    <div style="text-align: center; padding: 20px;">
                        <span style="font-size: 48px;">❌</span>
                        <h3 style="color: var(--danger); margin-top: 12px;">Deal Cancelled</h3>
                    </div>
                </#if>

                <div style="margin-top: 24px; text-align: center;">
                    <a href="/deals" class="btn btn-outline">← Back to My Deals</a>
                    <a href="/orders" class="btn btn-outline">View Orders</a>
                </div>
            </div>
        </div>
    </div>

    <div id="disputeModal" style="display: none; position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.8); z-index: 2000; align-items: center; justify-content: center;">
        <div class="card" style="max-width: 500px; width: 100%;">
            <h3 style="color: var(--white); margin-bottom: 16px;">Open Dispute</h3>
            <p style="color: var(--text-secondary); margin-bottom: 16px;">
                Please describe the issue. Our support team will review the case.
            </p>
            <form action="/deals/${deal.id}/dispute" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <div class="form-group">
                    <textarea name="reason" class="form-control" rows="4" required placeholder="Describe the issue..."></textarea>
                </div>
                <div style="display: flex; gap: 12px;">
                    <button type="submit" class="btn btn-primary" style="flex: 1;">Submit Dispute</button>
                    <button type="button" class="btn btn-outline" onclick="closeDispute()">Cancel</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        function openDispute() {
            document.getElementById('disputeModal').style.display = 'flex';
        }

        function closeDispute() {
            document.getElementById('disputeModal').style.display = 'none';
        }

        <#if !deal.completed && !deal.disputed && !deal.cancelled>
        setInterval(function() {
            window.location.reload();
        }, 30000);
        </#if>
    </script>
</@layout>