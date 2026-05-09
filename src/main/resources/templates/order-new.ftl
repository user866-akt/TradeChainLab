<#include "layout.ftl">
<@layout title="Create Order">
    <style>
        .create-order-page {
            padding: 40px 0;
            max-width: 700px;
            margin: 0 auto;
        }

        .rate-preview {
            background: var(--background);
            border-radius: var(--border-radius-sm);
            padding: 20px;
            margin: 24px 0;
            text-align: center;
            border: 1px solid rgba(252, 163, 17, 0.2);
        }

        .rate-value {
            font-size: 28px;
            font-weight: 700;
            color: var(--accent);
        }

        .rate-label {
            font-size: 13px;
            color: var(--text-muted);
            margin-top: 4px;
        }

        .conversion-result {
            font-size: 20px;
            font-weight: 600;
            color: var(--white);
            margin-top: 12px;
        }

        .loading-spinner {
            display: inline-block;
            width: 20px;
            height: 20px;
            border: 2px solid rgba(252, 163, 17, 0.3);
            border-top-color: var(--accent);
            border-radius: 50%;
            animation: spin 0.8s linear infinite;
        }

        @keyframes spin {
            to { transform: rotate(360deg); }
        }

        .market-badge {
            display: inline-block;
            background: rgba(46, 204, 113, 0.15);
            color: var(--success);
            padding: 4px 10px;
            border-radius: 12px;
            font-size: 11px;
            font-weight: 600;
            margin-left: 8px;
        }

        .wallet-info {
            background: rgba(255, 255, 255, 0.03);
            border-radius: var(--border-radius-sm);
            padding: 12px 16px;
            margin-top: 8px;
            font-size: 13px;
            color: var(--text-secondary);
        }

        .wallet-balance {
            color: var(--white);
            font-weight: 600;
        }
    </style>

    <div class="create-order-page">
        <div class="container">
            <div class="card">
                <div style="margin-bottom: 24px;">
                    <h1 style="color: var(--white); margin-bottom: 8px;">Create Exchange Offer</h1>
                    <p style="color: var(--text-secondary);">Offer your crypto or fiat for exchange</p>
                </div>

                <#if error??>
                    <div class="alert alert-error">
                        <span>⚠️</span>
                        <span>${error}</span>
                    </div>
                </#if>

                <form action="/orders" method="post" id="orderForm">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
                        <div class="form-group">
                            <label for="sellCurrencyCode">💸 I want to sell</label>
                            <select id="sellCurrencyCode"
                                    name="sellCurrencyCode"
                                    class="form-control"
                                    required
                                    onchange="updateRate()">
                                <option value="">Select currency</option>
                                <#list currencies as c>
                                    <option value="${c.code}"
                                            data-type="${c.type}"
                                            <#if orderDto.sellCurrencyCode?? && orderDto.sellCurrencyCode == c.code>selected</#if>>
                                        ${c.code} - ${c.name}
                                    </option>
                                </#list>
                            </select>
                            <div class="wallet-info" id="sellWalletInfo" style="display: none;">
                                Your balance: <span class="wallet-balance" id="sellBalance">-</span>
                            </div>
                        </div>

                        <div class="form-group">
                            <label for="buyCurrencyCode">💰 I want to receive</label>
                            <select id="buyCurrencyCode"
                                    name="buyCurrencyCode"
                                    class="form-control"
                                    required
                                    onchange="updateRate()">
                                <option value="">Select currency</option>
                                <#list currencies as c>
                                    <option value="${c.code}"
                                            data-type="${c.type}"
                                            <#if orderDto.buyCurrencyCode?? && orderDto.buyCurrencyCode == c.code>selected</#if>>
                                        ${c.code} - ${c.name}
                                    </option>
                                </#list>
                            </select>
                        </div>
                    </div>

                    <div class="form-group">
                        <label for="sellAmount">📊 Amount to sell</label>
                        <input type="number"
                               id="sellAmount"
                               name="sellAmount"
                               class="form-control"
                               step="0.00000001"
                               min="0.00000001"
                               placeholder="0.00"
                               value="${orderDto.sellAmount!''}"
                               required
                               oninput="updateRate()">
                    </div>

                    <div class="form-group">
                        <label for="rate">
                            📈 Exchange Rate
                            <span class="market-badge" id="marketBadge" style="display: none;">Market Rate</span>
                        </label>
                        <div style="display: flex; gap: 12px; align-items: center;">
                            <input type="number"
                                   id="rate"
                                   name="rate"
                                   class="form-control"
                                   step="0.00000001"
                                   min="0.00000001"
                                   placeholder="Auto-calculated"
                                   value="${orderDto.rate!''}">
                            <button type="button"
                                    class="btn btn-outline"
                                    onclick="resetToMarketRate()"
                                    style="white-space: nowrap;">
                                ↻ Reset
                            </button>
                        </div>
                        <small style="color: var(--text-secondary); display: block; margin-top: 6px;">
                            Leave empty to use current market rate. You can set your own rate.
                        </small>
                    </div>

                    <div class="rate-preview" id="ratePreview" style="display: none;">
                        <div class="rate-label">Current Market Rate</div>
                        <div class="rate-value" id="currentRateDisplay">-</div>
                        <div class="rate-label">1 <span id="rateFrom">-</span> ≈ <span id="rateTo">-</span> <span id="rateTarget">-</span></div>
                        <div class="conversion-result" id="conversionResult"></div>
                    </div>

                    <div class="form-group">
                        <label for="comment">💬 Comment (optional)</label>
                        <textarea id="comment"
                                  name="comment"
                                  class="form-control"
                                  rows="3"
                                  placeholder="Add any conditions or notes for traders..."
                                  style="resize: vertical;">${orderDto.comment!''}</textarea>
                    </div>

                    <div style="display: flex; gap: 16px; margin-top: 32px;">
                        <button type="submit" class="btn btn-primary" style="flex: 1;">
                            🚀 Create Offer
                        </button>
                        <a href="/orders" class="btn btn-outline">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <script>
        let marketRate = null;

        async function updateRate() {
            const sellCurrency = document.getElementById('sellCurrencyCode').value;
            const buyCurrency = document.getElementById('buyCurrencyCode').value;
            const amount = document.getElementById('sellAmount').value;
            const ratePreview = document.getElementById('ratePreview');
            const currentRateDisplay = document.getElementById('currentRateDisplay');
            const rateFrom = document.getElementById('rateFrom');
            const rateTo = document.getElementById('rateTo');
            const rateTarget = document.getElementById('rateTarget');
            const conversionResult = document.getElementById('conversionResult');
            const marketBadge = document.getElementById('marketBadge');
            const rateInput = document.getElementById('rate');

            if (!sellCurrency || !buyCurrency || sellCurrency === buyCurrency) {
                ratePreview.style.display = 'none';
                marketBadge.style.display = 'none';
                return;
            }

            try {
                const response = await fetch(
                    '/orders/api/rate?from=' + sellCurrency + '&to=' + buyCurrency +
                    (amount ? '&amount=' + amount : '')
                );
                const data = await response.json();

                marketRate = data.rate;

                ratePreview.style.display = 'block';
                currentRateDisplay.textContent = data.rate;
                rateFrom.textContent = sellCurrency;
                rateTo.textContent = data.rate;
                rateTarget.textContent = buyCurrency;

                if (data.converted) {
                    conversionResult.textContent = 'You\'ll receive ~ ' + data.converted + ' ' + buyCurrency;
                } else {
                    conversionResult.textContent = '';
                }

                if (!rateInput.value || rateInput.dataset.auto === 'true') {
                    rateInput.value = data.rate;
                    rateInput.dataset.auto = 'true';
                }

                if (rateInput.dataset.auto === 'true') {
                    marketBadge.style.display = 'inline-block';
                } else {
                    marketBadge.style.display = 'none';
                }

            } catch (error) {
                console.error('Failed to fetch rate:', error);
                ratePreview.style.display = 'none';
            }
        }

        function resetToMarketRate() {
            const rateInput = document.getElementById('rate');
            if (marketRate) {
                rateInput.value = marketRate;
                rateInput.dataset.auto = 'true';
                document.getElementById('marketBadge').style.display = 'inline-block';
            }
        }

        document.addEventListener('DOMContentLoaded', function() {
            const rateInput = document.getElementById('rate');
            const marketBadge = document.getElementById('marketBadge');

            rateInput.addEventListener('input', function() {
                rateInput.dataset.auto = 'false';
                marketBadge.style.display = 'none';
            });

            const sellCurrency = document.getElementById('sellCurrencyCode').value;
            const buyCurrency = document.getElementById('buyCurrencyCode').value;
            if (sellCurrency && buyCurrency && sellCurrency !== buyCurrency) {
                updateRate();
            }

            document.getElementById('orderForm').addEventListener('submit', function(e) {
                const sell = document.getElementById('sellCurrencyCode').value;
                const buy = document.getElementById('buyCurrencyCode').value;
                if (sell === buy) {
                    e.preventDefault();
                    alert('Sell and buy currencies must be different');
                }
            });
        });
    </script>
</@layout>