/**
 * NextAI Water Sort Magic Suite — Web CMS Administration Portal (`/cms`)
 * Provides real-time management of Remote Config, 34 A/B Experiments, 13 IAP SKUs,
 * Player Profiles, Idempotent IAP Verification & OLAP Analytics Views.
 */

export function renderCmsDashboardHtml(port: number): string {
  return `<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>NextAI Water Sort Magic — Backend CMS & OLAP Console</title>
  <style>
    :root {
      --bg: #0f172a;
      --panel: #1e293b;
      --border: rgba(255,255,255,0.12);
      --accent: #38bdf8;
      --gold: #fbbf24;
      --green: #22c55e;
      --text: #f8fafc;
      --muted: #94a3b8;
    }
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      font-family: 'Segoe UI', system-ui, sans-serif;
      background: var(--bg);
      color: var(--text);
      padding: 20px;
    }
    header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: var(--panel);
      border: 1px solid var(--border);
      padding: 16px 22px;
      border-radius: 14px;
      margin-bottom: 20px;
    }
    header h1 { font-size: 19px; color: var(--accent); }
    header p { font-size: 12px; color: var(--muted); margin-top: 4px; }
    .btn {
      background: var(--accent);
      color: #090d16;
      border: none;
      padding: 8px 14px;
      border-radius: 8px;
      font-weight: 700;
      font-size: 12px;
      cursor: pointer;
      text-decoration: none;
    }
    .grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(460px, 1fr));
      gap: 18px;
    }
    .card {
      background: var(--panel);
      border: 1px solid var(--border);
      border-radius: 14px;
      padding: 18px;
    }
    .card h2 {
      font-size: 15px;
      color: var(--gold);
      margin-bottom: 12px;
      display: flex;
      justify-content: space-between;
    }
    table {
      width: 100%;
      border-collapse: collapse;
      font-size: 12px;
    }
    th, td {
      padding: 8px 6px;
      border-bottom: 1px solid rgba(255,255,255,0.07);
      text-align: left;
    }
    th { color: var(--accent); }
    .badge {
      padding: 2px 8px;
      border-radius: 99px;
      font-size: 10px;
      font-weight: 700;
      background: rgba(34,197,94,0.2);
      color: #4ade80;
    }
  </style>
</head>
<body>
  <header>
    <div>
      <h1>NextAI Water Sort Magic — Internal CMS & Relational/OLAP Console</h1>
      <p>Package: <strong>com.nextai.global.watersort</strong> | Active Port: <strong>${port}</strong> | Ad Mode: <strong>Google Official Test Keys</strong></p>
    </div>
    <div style="display:flex;gap:10px;">
      <a class="btn" href="/play">Mở Web Game HTML5 Tổng Hợp (/play)</a>
      <a class="btn" style="background:#fbbf24;" href="/api/v1/olap/summary" target="_blank">OLAP JSON</a>
    </div>
  </header>

  <div class="grid">
    <div class="card">
      <h2><span>1. OLAP Cohort LTV View</span><span class="badge">LIVE SQL VIEW</span></h2>
      <table id="olap-table">
        <thead><tr><th>Cohort Group</th><th>Players</th><th>Avg Level</th><th>Total Coins</th><th>LTV (USD)</th></tr></thead>
        <tbody></tbody>
      </table>
    </div>

    <div class="card">
      <h2><span>2. 10 Chế Độ Chơi (Game Modes Catalog)</span><span class="badge">10 MODES</span></h2>
      <table id="modes-table">
        <thead><tr><th>ID</th><th>Mode Code</th><th>Tên Chế Độ</th><th>Ống</th><th>Số Màn</th></tr></thead>
        <tbody></tbody>
      </table>
    </div>

    <div class="card">
      <h2><span>3. 13 Gói IAP Chuẩn NextAI (Idempotent Billing)</span><span class="badge">13 SKUS</span></h2>
      <table id="iap-table">
        <thead><tr><th>SKU Code</th><th>Tên Gói</th><th>Giá</th><th>Xu + Đạo Cụ</th><th>Test Mua</th></tr></thead>
        <tbody></tbody>
      </table>
    </div>

    <div class="card">
      <h2><span>4. 34 Thí Nghiệm A/B Testing (A1001..A1036)</span><span class="badge">34 EXPS</span></h2>
      <div style="max-height:310px;overflow-y:auto;">
        <table id="ab-table">
          <thead><tr><th>Mã</th><th>Tên Thí Nghiệm</th><th>Active Variant</th><th>Các Nhóm</th></tr></thead>
          <tbody></tbody>
        </table>
      </div>
    </div>
  </div>

  <script>
    async function loadDashboard() {
      const [olapRes, modesRes, iapRes, abRes] = await Promise.all([
        fetch('/api/v1/olap/summary').then(r => r.json()),
        fetch('/api/v1/modes').then(r => r.json()),
        fetch('/api/v1/iap/catalog').then(r => r.json()),
        fetch('/api/v1/config/ab-test').then(r => r.json())
      ]);

      const olapBody = document.querySelector('#olap-table tbody');
      olapBody.innerHTML = olapRes.olap_cohort_ltv_view.map(r => \`
        <tr>
          <td><strong>\${r.cohort_ab_group}</strong></td>
          <td>\${r.player_count}</td>
          <td>\${r.avg_level}</td>
          <td>\${r.total_coins_held.toLocaleString()}</td>
          <td style="color:#4ade80;font-weight:700;">$\${r.total_ltv_usd}</td>
        </tr>\`).join('');

      const modesBody = document.querySelector('#modes-table tbody');
      modesBody.innerHTML = modesRes.modes.map(m => \`
        <tr>
          <td>\${m.modeId}</td>
          <td><code>\${m.modeCode}</code></td>
          <td>\${m.modeNameVi}</td>
          <td>\${m.tubeCapacity} tầng</td>
          <td>\${m.levelCount}</td>
        </tr>\`).join('');

      const iapBody = document.querySelector('#iap-table tbody');
      iapBody.innerHTML = iapRes.products.map(p => \`
        <tr>
          <td><code>\${p.skuCode.replace('com.nextai.global.watersort.', '')}</code></td>
          <td>\${p.productName}</td>
          <td style="color:#fbbf24;font-weight:700;">$\${p.priceUsd}</td>
          <td>+\${p.coinsGranted}c / +\${p.undoGranted}U / +\${p.addBottleGranted}B</td>
          <td><button class="btn" style="padding:4px 8px;font-size:10px;" onclick="simulateBuy('\${p.skuCode}')">Verify IAP</button></td>
        </tr>\`).join('');

      const abBody = document.querySelector('#ab-table tbody');
      abBody.innerHTML = abRes.experiments.map(e => \`
        <tr>
          <td><strong>\${e.expCode}</strong></td>
          <td>\${e.name}</td>
          <td><span class="badge">\${e.activeVariant}</span></td>
          <td>\${e.variants.join(', ')}</td>
        </tr>\`).join('');
    }

    async function simulateBuy(skuCode) {
      const txId = 'TX_CMS_' + Date.now();
      const res = await fetch('/api/v1/iap/verify', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ transactionId: txId, playerId: 'PLY_NEXTAI_001', skuCode })
      }).then(r => r.json());
      alert('Đã nạp thành công gói ' + skuCode + ' cho PLY_NEXTAI_001! Số dư xu mới: ' + res.player.coinsBalance);
      loadDashboard();
    }

    loadDashboard();
  </script>
</body>
</html>`;
}
