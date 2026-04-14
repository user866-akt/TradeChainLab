<#include "layout.ftl">
<@layout title="Dashboard">
    <div style="padding: 40px 0;">
        <div class="container">
            <!-- Welcome Card -->
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); font-size: 32px; margin-bottom: 8px;">
                            Welcome back, ${username!"User"}! 👋
                        </h1>
                        <div style="display: flex; gap: 16px; align-items: center;">
                            <#if emailConfirmed?? && emailConfirmed>
                                <span class="badge badge-success">✓ Email Verified</span>
                            <#else>
                                <span class="badge badge-warning">⚠️ Email not verified</span>
                                <a href="/resend-confirmation" class="btn btn-outline" style="padding: 6px 16px; font-size: 12px;">Resend verification</a>
                            </#if>
                        </div>
                    </div>
                    <div style="display: flex; gap: 32px;">
                        <div style="text-align: center;">
                            <div style="color: var(--text-secondary); font-size: 14px; margin-bottom: 4px;">Account Type</div>
                            <div style="color: var(--white); font-weight: 600;">${role!"User"}</div>
                        </div>
                        <div style="text-align: center;">
                            <div style="color: var(--text-secondary); font-size: 14px; margin-bottom: 4px;">Member Since</div>
                            <div style="color: var(--white); font-weight: 600;">
                                <#if createdAt??>
                                    <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                    ${months[createdAt.monthValue - 1]} ${createdAt.year}
                                <#else>
                                    N/A
                                </#if>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Quick Actions Grid -->
            <div style="margin-bottom: 40px;">
                <h2 style="color: var(--white); margin-bottom: 24px;">Quick Actions</h2>
                <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(260px, 1fr)); gap: 24px;">
                    <a href="/wallets" class="card" style="text-decoration: none; padding: 28px;">
                        <div style="font-size: 40px; margin-bottom: 16px;">💰</div>
                        <h3 style="color: var(--white); margin-bottom: 8px;">My Wallets</h3>
                        <p style="color: var(--text-secondary); margin-bottom: 16px;">View balances and manage your wallets</p>
                        <span style="color: var(--accent); font-weight: 600;">View Wallets →</span>
                    </a>

                    <a href="/deposit/new" class="card" style="text-decoration: none; padding: 28px;">
                        <div style="font-size: 40px; margin-bottom: 16px;">💵</div>
                        <h3 style="color: var(--white); margin-bottom: 8px;">Deposit Funds</h3>
                        <p style="color: var(--text-secondary); margin-bottom: 16px;">Add crypto or fiat to your account</p>
                        <span style="color: var(--accent); font-weight: 600;">Make Deposit →</span>
                    </a>

                    <a href="/deposit/history" class="card" style="text-decoration: none; padding: 28px;">
                        <div style="font-size: 40px; margin-bottom: 16px;">📊</div>
                        <h3 style="color: var(--white); margin-bottom: 8px;">Transaction History</h3>
                        <p style="color: var(--text-secondary); margin-bottom: 16px;">View all your deposits and transactions</p>
                        <span style="color: var(--accent); font-weight: 600;">View History →</span>
                    </a>

                    <a href="/exchange" class="card" style="text-decoration: none; padding: 28px;">
                        <div style="font-size: 40px; margin-bottom: 16px;">🔄</div>
                        <h3 style="color: var(--white); margin-bottom: 8px;">Exchange</h3>
                        <p style="color: var(--text-secondary); margin-bottom: 16px;">Trade cryptocurrencies P2P</p>
                        <span style="color: var(--accent); font-weight: 600;">Start Trading →</span>
                    </a>
                </div>
            </div>

            <!-- Recent Activity -->
            <div class="card">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
                    <h2 style="color: var(--white);">Recent Activity</h2>
                    <a href="/deposit/history" style="color: var(--accent); text-decoration: none; font-weight: 600;">View All →</a>
                </div>

                <#if recentDeposits?? && recentDeposits?has_content>
                    <div style="display: flex; flex-direction: column; gap: 16px;">
                        <#list recentDeposits as deposit>
                            <div style="display: flex; align-items: center; gap: 16px; padding: 16px; background: var(--background); border-radius: var(--border-radius-sm);">
                                <div style="width: 48px; height: 48px; display: flex; align-items: center; justify-content: center; background: var(--white); border-radius: 12px; font-size: 24px;">
                                    <#if deposit.status == "CONFIRMED">✅
                                    <#elseif deposit.status == "PENDING">⏳
                                    <#else>❌
                                    </#if>
                                </div>
                                <div style="flex: 1;">
                                    <div style="font-weight: 600; color: var(--white); margin-bottom: 4px;">
                                        Deposit ${deposit.amount} ${deposit.currency.code}
                                    </div>
                                    <div style="font-size: 14px; color: var(--text-secondary);">
                                        <#if deposit.createdAt??>
                                            <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                            ${months[deposit.createdAt.monthValue - 1]} ${deposit.createdAt.dayOfMonth}, ${deposit.createdAt.hour}:${deposit.createdAt.minute?string("00")}
                                        <#else>
                                            Date not available
                                        </#if>
                                    </div>
                                </div>
                                <div>
                                    <span class="badge badge-${deposit.status?lower_case}">
                                        ${deposit.status}
                                    </span>
                                </div>
                            </div>
                        </#list>
                    </div>
                <#else>
                    <div style="text-align: center; padding: 48px;">
                        <div style="font-size: 48px; margin-bottom: 16px;">📭</div>
                        <p style="color: var(--text-secondary); margin-bottom: 24px;">No recent activity</p>
                        <a href="/deposit/new" class="btn btn-primary">Make your first deposit</a>
                    </div>
                </#if>
            </div>
        </div>
    </div>
</@layout>