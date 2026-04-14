<#include "layout.ftl">
<@layout title="Home">
    <style>
        .btn-large {
            padding: 16px 32px !important;
            font-size: 16px !important;
            border-radius: 40px !important;
        }

        .hero-section {
            background: linear-gradient(135deg, var(--background) 0%, #1a2f4f 100%);
            padding: 80px 0;
            color: var(--white);
        }

        .hero-title {
            font-size: 48px;
            font-weight: 800;
            margin-bottom: 24px;
            line-height: 1.2;
            color: var(--white);
        }

        .hero-subtitle {
            font-size: 18px;
            margin-bottom: 32px;
            opacity: 0.9;
            color: var(--gray-light);
        }

        .stat-number {
            font-size: 32px;
            font-weight: 700;
            color: var(--accent);
        }

        .stat-label {
            opacity: 0.8;
            color: var(--gray-light);
        }

        .feature-card {
            text-align: center;
            padding: 32px;
        }

        .feature-icon {
            font-size: 48px;
            margin-bottom: 20px;
        }

        .floating-card {
            position: absolute;
            padding: 20px;
            background: rgba(255, 255, 255, 0.1);
            backdrop-filter: blur(10px);
            border-radius: var(--border-radius-md);
            box-shadow: var(--shadow-lg);
            border: 1px solid rgba(252, 163, 17, 0.2);
        }
    </style>

    <!-- Hero Section -->
    <section class="hero-section">
        <div class="container">
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 60px; align-items: center;">
                <div>
                    <h1 class="hero-title">
                        Trade Crypto<br>
                        <span style="color: var(--accent);">P2P & Secure</span>
                    </h1>
                    <p class="hero-subtitle">
                        TradeChainLab is the most secure P2P cryptocurrency exchange platform.
                        Trade Bitcoin, Ethereum, USDT and more with users worldwide.
                    </p>
                    <div style="display: flex; gap: 16px;">
                        <a href="/login?register" class="btn btn-primary btn-large">Start Trading →</a>
                        <a href="/how-it-works" class="btn btn-outline btn-large">How it works</a>
                    </div>
                    <div style="display: flex; gap: 48px; margin-top: 48px;">
                        <div>
                            <div class="stat-number">50K+</div>
                            <div class="stat-label">Active Traders</div>
                        </div>
                        <div>
                            <div class="stat-number">$100M+</div>
                            <div class="stat-label">Trading Volume</div>
                        </div>
                        <div>
                            <div class="stat-number">0%</div>
                            <div class="stat-label">Fee for makers</div>
                        </div>
                    </div>
                </div>
                <div style="position: relative; height: 400px;">
                    <div class="floating-card" style="top: 0; right: 0; animation: float 3s ease-in-out infinite;">
                        <span style="font-size: 20px; font-weight: 600; color: var(--white);">₿ 0.45 BTC</span>
                        <br>
                        <small style="color: var(--gray-light);">≈ $42,500</small>
                    </div>
                    <div class="floating-card" style="top: 120px; left: 0; animation: float 3s ease-in-out infinite 0.5s;">
                        <span style="font-size: 20px; font-weight: 600; color: var(--white);">Ξ 12.8 ETH</span>
                        <br>
                        <small style="color: var(--gray-light);">≈ $38,400</small>
                    </div>
                    <div class="floating-card" style="bottom: 80px; right: 40px; animation: float 3s ease-in-out infinite 1s;">
                        <span style="font-size: 20px; font-weight: 600; color: var(--white);">⚡ Instant</span>
                        <br>
                        <small style="color: var(--gray-light);">P2P Exchange</small>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Features Section -->
    <section style="padding: 80px 0;">
        <div class="container">
            <h2 style="color: var(--white); font-size: 36px; text-align: center; margin-bottom: 48px;">Why Choose TradeChainLab?</h2>
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 32px;">
                <div class="card feature-card">
                    <div class="feature-icon">🔒</div>
                    <h3 style="color: var(--white); margin-bottom: 12px;">Secure Escrow</h3>
                    <p style="color: var(--text-secondary);">All trades are protected by our smart escrow system ensuring safe transactions.</p>
                </div>
                <div class="card feature-card">
                    <div class="feature-icon">⚡</div>
                    <h3 style="color: var(--white); margin-bottom: 12px;">Fast Transactions</h3>
                    <p style="color: var(--text-secondary);">Instant trade matching and quick settlement for all supported currencies.</p>
                </div>
                <div class="card feature-card">
                    <div class="feature-icon">🌍</div>
                    <h3 style="color: var(--white); margin-bottom: 12px;">Global Community</h3>
                    <p style="color: var(--text-secondary);">Connect with traders from over 100 countries worldwide.</p>
                </div>
                <div class="card feature-card">
                    <div class="feature-icon">📱</div>
                    <h3 style="color: var(--white); margin-bottom: 12px;">24/7 Support</h3>
                    <p style="color: var(--text-secondary);">Our support team is always ready to help you with any issues.</p>
                </div>
            </div>
        </div>
    </section>

    <!-- CTA Section -->
    <section style="padding: 60px 0; background: var(--black);">
        <div class="container">
            <div style="text-align: center;">
                <h2 style="color: var(--white); font-size: 36px; margin-bottom: 16px;">Ready to start trading?</h2>
                <p style="color: var(--gray-light); opacity: 0.9; margin-bottom: 32px; font-size: 18px;">Join thousands of traders already using TradeChainLab</p>
                <a href="/login?register" class="btn btn-primary btn-large">Create Free Account</a>
            </div>
        </div>
    </section>
</@layout>