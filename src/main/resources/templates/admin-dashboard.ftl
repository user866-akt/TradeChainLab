<#include "layout.ftl">
<@layout title="Admin Dashboard">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <h1 style="color: var(--white); margin-bottom: 8px;">Admin Dashboard</h1>
                <p style="color: var(--text-secondary);">System overview and management</p>
            </div>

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

            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 24px; margin-bottom: 40px;">
                <a href="/admin/users" class="card" style="text-decoration: none; padding: 28px; text-align: center;">
                    <div style="font-size: 40px; margin-bottom: 12px;">👥</div>
                    <div style="font-size: 36px; font-weight: 800; color: var(--accent); margin-bottom: 4px;">
                        ${stats.totalUsers}
                    </div>
                    <div style="color: var(--text-secondary);">Total Users</div>
                </a>

                <a href="/admin/deals" class="card" style="text-decoration: none; padding: 28px; text-align: center;">
                    <div style="font-size: 40px; margin-bottom: 12px;">🔄</div>
                    <div style="font-size: 36px; font-weight: 800; color: var(--warning); margin-bottom: 4px;">
                        ${stats.activeDeals}
                    </div>
                    <div style="color: var(--text-secondary);">Active Deals</div>
                </a>

                <a href="/admin/deals?status=COMPLETED" class="card" style="text-decoration: none; padding: 28px; text-align: center;">
                    <div style="font-size: 40px; margin-bottom: 12px;">✅</div>
                    <div style="font-size: 36px; font-weight: 800; color: var(--success); margin-bottom: 4px;">
                        ${stats.completedDeals}
                    </div>
                    <div style="color: var(--text-secondary);">Completed Deals</div>
                </a>

                <a href="/admin/disputes" class="card" style="text-decoration: none; padding: 28px; text-align: center;">
                    <div style="font-size: 40px; margin-bottom: 12px;">🚨</div>
                    <div style="font-size: 36px; font-weight: 800; color: var(--danger); margin-bottom: 4px;">
                        ${stats.openDisputes}
                    </div>
                    <div style="color: var(--text-secondary);">Open Disputes</div>
                </a>

                <a href="/admin/currencies" class="card" style="text-decoration: none; padding: 28px; text-align: center;">
                    <div style="font-size: 40px; margin-bottom: 12px;">💱</div>
                    <div style="font-size: 36px; font-weight: 800; color: var(--info); margin-bottom: 4px;">
                        ${stats.totalCurrencies}
                    </div>
                    <div style="color: var(--text-secondary);">Currencies</div>
                </a>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 32px;">
                <div class="card">
                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                        <h2 style="color: var(--white);">Open Disputes</h2>
                        <a href="/admin/disputes" style="color: var(--accent); font-weight: 600; text-decoration: none;">View All →</a>
                    </div>
                    <#if openDisputes?? && openDisputes?has_content>
                        <div style="display: flex; flex-direction: column; gap: 12px;">
                            <#list openDisputes as dispute>
                                <a href="/admin/disputes/${dispute.id}" style="text-decoration: none; padding: 16px; background: var(--background); border-radius: var(--border-radius-sm); display: block;">
                                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
                                        <span style="color: var(--white); font-weight: 600;">Dispute #${dispute.id}</span>
                                        <span class="badge badge-danger">OPEN</span>
                                    </div>
                                    <div style="color: var(--text-secondary); font-size: 14px;">
                                        Deal #${dispute.deal.id} · by ${dispute.openedBy.username}
                                    </div>
                                    <div style="color: var(--text-muted); font-size: 13px; margin-top: 4px;">
                                        ${dispute.reason?substring(0, (dispute.reason?length < 80)?then(dispute.reason?length, 80))}...
                                    </div>
                                    <div style="color: var(--text-muted); font-size: 11px; margin-top: 6px;">
                                        <@formatDateTime dispute.createdAt />
                                    </div>
                                </a>
                            </#list>
                        </div>
                    <#else>
                        <div style="text-align: center; padding: 40px; color: var(--text-secondary);">
                            <div style="font-size: 40px; margin-bottom: 12px;">🎉</div>
                            <p>No open disputes</p>
                        </div>
                    </#if>
                </div>

                <div class="card">
                    <h2 style="color: var(--white); margin-bottom: 20px;">Quick Actions</h2>
                    <div style="display: flex; flex-direction: column; gap: 12px;">
                        <a href="/admin/users" class="btn btn-outline" style="text-align: left; width: 100%;">
                            👥 Manage Users
                        </a>
                        <a href="/admin/deals" class="btn btn-outline" style="text-align: left; width: 100%;">
                            🔄 View All Deals
                        </a>
                        <a href="/admin/disputes" class="btn btn-primary" style="text-align: left; width: 100%;">
                            🚨 Resolve Disputes
                        </a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</@layout>