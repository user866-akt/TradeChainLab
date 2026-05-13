<#include "layout.ftl">
<@layout title="My Wallets">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <h1 style="color: var(--white); margin-bottom: 8px;">My Wallets</h1>
                <p style="color: var(--text-secondary);">Manage your cryptocurrency and fiat wallets</p>
            </div>

            <div class="card" style="margin-bottom: 32px; background: linear-gradient(135deg, var(--background) 0%, var(--accent) 100%);">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h3 style="color: var(--white); margin-bottom: 8px; opacity: 0.9;">Total Balance</h3>
                        <div id="totalBalanceDisplay" style="font-size: 48px; font-weight: 700; color: var(--white);">
                            Loading...
                        </div>
                    </div>
                    <div>
                        <select id="currencySelector" class="form-control" style="width: auto; min-width: 200px; background: rgba(0, 0, 0, 0.3); border: 1px solid rgba(255, 255, 255, 0.2); color: var(--white);">
                            <#list availableCurrencies as currency>
                                <option value="${currency.code}" <#if currency.code == "USD">selected</#if>>
                                    ${currency.code} - ${currency.name}
                                </option>
                            </#list>
                        </select>
                    </div>
                </div>
            </div>

            <div class="card">
                <#if wallets?? && wallets?has_content>
                    <div class="table-wrapper">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Currency</th>
                                <th>Type</th>
                                <th>Balance</th>
                                <th>Reserved</th>
                                <th>Available</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <#list wallets as wallet>
                                <tr>
                                    <td>
                                        <div style="display: flex; align-items: center; gap: 12px;">
                                            <#if wallet.iconUrl??>
                                                <img src="${wallet.iconUrl}" alt="${wallet.currencyCode}" style="width: 24px; height: 24px;">
                                            <#else>
                                                <div style="width: 24px; height: 24px; background: var(--accent); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: var(--white); font-size: 12px;">
                                                    ${wallet.currencyCode?substring(0,1)}
                                                </div>
                                            </#if>
                                            <div>
                                                <strong style="color: var(--white);">${wallet.currencyCode}</strong><br>
                                                <small style="color: var(--text-secondary);">${wallet.currencyName}</small>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <#if wallet.currencyType == "CRYPTO">
                                            <span class="badge badge-info">Crypto</span>
                                        <#else>
                                            <span class="badge badge-success">Fiat</span>
                                        </#if>
                                    </td>
                                    <td style="font-weight: 600;">${wallet.balance}</td>
                                    <td style="color: var(--text-secondary);">${wallet.reservedBalance}</td>
                                    <td><strong style="color: var(--success);">${wallet.availableBalance}</strong></td>
                                    <td>
                                        <a href="/deposit/new?currency=${wallet.currencyCode}" class="btn btn-primary" style="padding: 8px 16px; font-size: 12px;">Deposit</a>
                                    </td>
                                </tr>
                            </#list>
                            </tbody>
                        </table>
                    </div>
                <#else>
                    <div style="text-align: center; padding: 60px 20px;">
                        <div style="font-size: 64px; margin-bottom: 20px;">💳</div>
                        <h3 style="color: var(--white); margin-bottom: 12px;">No wallets found</h3>
                        <p style="color: var(--text-secondary); margin-bottom: 24px;">Please contact support if you think this is an error.</p>
                    </div>
                </#if>
            </div>

            <div style="display: flex; gap: 16px; justify-content: center; margin-top: 32px;">
                <a href="/deposit/new" class="btn btn-primary">💰 New Deposit</a>
                <a href="/history" class="btn btn-outline">📊 History</a>
                <a href="/dashboard" class="btn btn-outline">← Back to Dashboard</a>
            </div>
        </div>
    </div>

    <script>
        const balanceCache = new Map();

        async function changeCurrency(currencyCode) {
            const displayElement = document.getElementById('totalBalanceDisplay');
            const selector = document.getElementById('currencySelector');

            const originalHtml = displayElement.innerHTML;
            displayElement.innerHTML = '<span style="opacity: 0.7;">Loading...</span>';
            selector.disabled = true;

            try {
                let formattedAmount;

                if (balanceCache.has(currencyCode)) {
                    formattedAmount = balanceCache.get(currencyCode);
                } else {
                    const response = await fetch('/wallets/api/total-balance?currency=' + currencyCode);

                    if (!response.ok) {
                        const errorData = await response.json();
                        displayElement.innerHTML = '<span style="color: var(--danger); font-size: 16px;">Error: ' + (errorData.error || 'Failed to load') + '</span>';
                        selector.disabled = false;
                        return;
                    }

                    const data = await response.json();
                    formattedAmount = data.formatted;

                    balanceCache.set(currencyCode, formattedAmount);
                }

                displayElement.innerHTML = formattedAmount;

            } catch (error) {
                console.error('Error fetching balance:', error);
                displayElement.innerHTML = originalHtml;
                alert('Failed to load balance. Please try again.');
            } finally {
                selector.disabled = false;
            }
        }

        document.addEventListener('DOMContentLoaded', function() {
            const selector = document.getElementById('currencySelector');

            changeCurrency('USD');

            selector.addEventListener('change', function() {
                changeCurrency(this.value);
            });

            const popularCurrencies = ['EUR', 'RUB', 'GBP', 'JPY'];
            popularCurrencies.forEach(currency => {
                if (!balanceCache.has(currency)) {
                    fetch('/wallets/api/total-balance?currency=' + currency)
                        .then(response => response.json())
                        .then(data => balanceCache.set(currency, data.formatted))
                        .catch(() => {});
                }
            });
        });
    </script>
</@layout>