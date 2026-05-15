<#include "layout.ftl">
<@layout title="Resolve Dispute">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px; max-width: 900px; margin-left: auto; margin-right: auto;">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 32px;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 4px;">Dispute #${dispute.id}</h1>
                        <p style="color: var(--text-secondary);">
                            Deal #${deal.id} ·
                            <#if dispute.open>
                                <span style="color: var(--danger);">Open</span>
                            <#else>
                                <span style="color: var(--success);">Resolved</span>
                            </#if>
                        </p>
                    </div>
                    <a href="/admin/disputes" class="btn btn-outline">← Back</a>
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

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 24px; margin-bottom: 32px;">
                    <div style="padding: 20px; background: var(--background); border-radius: var(--border-radius-sm);">
                        <div style="color: var(--text-secondary); font-size: 13px; margin-bottom: 16px;">Dispute Info</div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Opened By</span><br>
                            <span style="color: var(--white); font-weight: 600;">${dispute.openedBy.username}</span>
                        </div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Status</span><br>
                            <#if dispute.open>
                                <span class="badge badge-danger">OPEN</span>
                            <#elseif dispute.resolvedInFavorBuyer>
                                <span class="badge badge-info">Resolved - Buyer</span>
                            <#elseif dispute.resolvedInFavorSeller>
                                <span class="badge badge-success">Resolved - Seller</span>
                            <#else>
                                <span class="badge">Closed</span>
                            </#if>
                        </div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Created</span><br>
                            <span style="color: var(--white);"><@formatDateTime dispute.createdAt /></span>
                        </div>
                        <#if dispute.resolvedAt??>
                            <div>
                                <span style="color: var(--text-muted); font-size: 12px;">Resolved</span><br>
                                <span style="color: var(--white);"><@formatDateTime dispute.resolvedAt /></span>
                            </div>
                        </#if>
                    </div>

                    <div style="padding: 20px; background: var(--background); border-radius: var(--border-radius-sm);">
                        <div style="color: var(--text-secondary); font-size: 13px; margin-bottom: 16px;">Deal Summary</div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Seller</span><br>
                            <span style="color: var(--white);">${deal.seller.username} → ${deal.sellAmount} ${deal.sellCurrency.code}</span>
                        </div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Buyer</span><br>
                            <span style="color: var(--white);">${deal.buyer.username} → ${deal.buyAmount?string("0.########")} ${deal.buyCurrency.code}</span>
                        </div>
                        <div>
                            <span style="color: var(--text-muted); font-size: 12px;">Deal Status</span><br>
                            <span style="color: var(--white);">${deal.status}</span>
                        </div>
                    </div>
                </div>

                <div style="padding: 20px; background: var(--background); border-radius: var(--border-radius-sm); margin-bottom: 32px;">
                    <div style="color: var(--text-secondary); font-size: 13px; margin-bottom: 12px;">Reason</div>
                    <p style="color: var(--white); line-height: 1.6;">${dispute.reason?html}</p>
                </div>

                <#if dispute.adminComment?? && dispute.adminComment != "">
                    <div style="padding: 20px; background: rgba(252, 163, 17, 0.05); border-radius: var(--border-radius-sm); margin-bottom: 32px; border-left: 3px solid var(--accent);">
                        <div style="color: var(--accent); font-size: 13px; margin-bottom: 8px;">Admin Comment</div>
                        <p style="color: var(--white); line-height: 1.6;">${dispute.adminComment?html}</p>
                    </div>
                </#if>

                <#if dispute.open>
                    <div class="card" style="padding: 24px;">
                        <h2 style="color: var(--white); margin-bottom: 20px;">Resolve Dispute</h2>
                        <form action="/admin/disputes/${dispute.id}/resolve" method="post">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                            <div class="form-group">
                                <label style="color: var(--text-secondary); margin-bottom: 12px; display: block;">Resolution</label>
                                <div style="display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 12px; margin-bottom: 20px;">
                                    <label style="padding: 16px; background: var(--background); border-radius: var(--border-radius-sm); cursor: pointer; border: 2px solid transparent; display: block; text-align: center;">
                                        <input type="radio" name="resolution" value="BUYER" required style="display: none;">
                                        <div style="font-size: 28px; margin-bottom: 8px;">👤</div>
                                        <div style="color: var(--white); font-weight: 600;">For Buyer</div>
                                        <div style="color: var(--text-muted); font-size: 12px; margin-top: 4px;">Refund to buyer</div>
                                    </label>
                                    <label style="padding: 16px; background: var(--background); border-radius: var(--border-radius-sm); cursor: pointer; border: 2px solid transparent; display: block; text-align: center;">
                                        <input type="radio" name="resolution" value="SELLER" required style="display: none;">
                                        <div style="font-size: 28px; margin-bottom: 8px;">🏪</div>
                                        <div style="color: var(--white); font-weight: 600;">For Seller</div>
                                        <div style="color: var(--text-muted); font-size: 12px; margin-top: 4px;">Complete exchange</div>
                                    </label>
                                    <label style="padding: 16px; background: var(--background); border-radius: var(--border-radius-sm); cursor: pointer; border: 2px solid transparent; display: block; text-align: center;">
                                        <input type="radio" name="resolution" value="CLOSE" required style="display: none;">
                                        <div style="font-size: 28px; margin-bottom: 8px;">🔒</div>
                                        <div style="color: var(--white); font-weight: 600;">Close Only</div>
                                        <div style="color: var(--text-muted); font-size: 12px; margin-top: 4px;">No action</div>
                                    </label>
                                </div>
                            </div>

                            <div class="form-group">
                                <label for="adminComment" style="color: var(--text-secondary);">Admin Comment</label>
                                <textarea id="adminComment"
                                          name="adminComment"
                                          class="form-control"
                                          rows="4"
                                          required
                                          placeholder="Explain the reason for this decision..."
                                          style="resize: vertical;"></textarea>
                            </div>

                            <button type="submit" class="btn btn-primary" style="width: 100%;">
                                Submit Resolution
                            </button>
                        </form>
                    </div>
                </#if>
            </div>
        </div>
    </div>

    <style>
        input[type="radio"]:checked + div + div + div,
        input[type="radio"]:checked + div + div {
            display: none;
        }
        label:has(input[type="radio"]:checked) {
            border-color: var(--accent) !important;
            background: rgba(252, 163, 17, 0.1) !important;
        }
    </style>
</@layout>