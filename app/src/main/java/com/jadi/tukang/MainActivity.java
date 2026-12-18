package com.jadi.tukang;

<!DOCTYPE html>
<html lang="id">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Bengkel Motor Simulator</title>
<style>
body {
  margin: 0;
  font-family: Arial, sans-serif;
  background: #202936;
  color: white;
}
header {
  background: #f39c12;
  color: #222;
  padding: 18px;
  text-align: center;
}
.container {
  max-width: 700px;
  margin: auto;
  padding: 15px;
}
.panel {
  background: #303d4d;
  padding: 18px;
  border-radius: 12px;
  margin-bottom: 15px;
}
.stats {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  flex-wrap: wrap;
}
.stat {
  background: #17212e;
  padding: 12px;
  border-radius: 8px;
  flex: 1;
  text-align: center;
}
button {
  background: #f39c12;
  color: #222;
  border: none;
  padding: 12px;
  border-radius: 8px;
  margin: 5px 3px;
  cursor: pointer;
  font-weight: bold;
}
button:hover { background: #ffc04d; }
button:disabled { opacity: .4; cursor: not-allowed; }
#log {
  background: #17212e;
  padding: 12px;
  border-radius: 8px;
  min-height: 75px;
  line-height: 1.6;
}
.motor {
  font-size: 65px;
  text-align: center;
}
.small { color: #bdc9d6; }
</style>
</head>
<body>

<header>
  <h1>🔧 BENGKEL MOTOR SIMULATOR</h1>
  <p>Jadilah montir profesional!</p>
</header>

<div class="container">

<div class="panel">
  <h2>📊 Status Bengkel</h2>
  <div class="stats">
    <div class="stat">💰<br>Uang<br>
      <b id="money">500000</b>
    </div>
    <div class="stat">⭐<br>Reputasi<br>
      <b id="rep">0</b>
    </div>
    <div class="stat">🔧<br>Motor Diservis<br>
      <b id="total">0</b>
    </div>
  </div>
</div>

<div class="panel">
  <h2>🏪 Bengkel Anda</h2>
  <div class="motor">🏍️</div>
  <p id="customer">Belum ada pelanggan.</p>
  <button onclick="newCustomer()">🚶 Panggil Pelanggan</button>
</div>

<div class="panel">
  <h2>🔍 Pemeriksaan Motor</h2>
  <p id="problem" class="small">
    Tunggu pelanggan datang.
  </p>
  <div id="choices"></div>
</div>

<div class="panel">
  <h2>🧰 Peralatan dan Suku Cadang</h2>
  <p>Pastikan uang bengkel cukup untuk membeli komponen.</p>
  <div id="parts">
    Oli: Rp20.000<br>
    Busi: Rp15.000<br>
    Kampas rem: Rp35.000<br>
    Aki: Rp100.000<br>
    Karburator: Rp75.000
  </div>
</div>

<div class="panel">
  <h2>📋 Catatan Bengkel</h2>
  <div id="log">
    Selamat datang di bengkel Anda!<br>
    Silakan panggil pelanggan pertama.
  </div>
</div>

</div>

<script>
let money = 500000;
let reputation = 0;
let total = 0;
let current = null;
let busy = false;

const repairs = [
  {
    problem: "Motor sulit dinyalakan.",
    answer: "Busi",
    price: 50000,
    cost: 15000
  },
  {
    problem: "Mesin motor terasa panas dan oli kotor.",
    answer: "Oli",
    price: 60000,
    cost: 20000
  },
  {
    problem: "Rem belakang kurang pakem.",
    answer: "Kampas rem",
    price: 80000,
    cost: 35000
  },
  {
    problem: "Lampu dan starter motor tidak berfungsi.",
    answer: "Aki",
    price: 150000,
    cost: 100000
  },
  {
    problem: "Motor tersendat-sendat saat digas.",
    answer: "Karburator",
    price: 120000,
    cost: 75000
  }
];

const names = [
  "Pak Budi", "Mas Andi", "Pak Joko",
  "Mbak Siti", "Mas Rudi", "Pak Ahmad"
];

function update() {
  document.getElementById("money").innerText =
    "Rp" + money.toLocaleString("id-ID");
  document.getElementById("rep").innerText = reputation;
  document.getElementById("total").innerText = total;
}

function log(message) {
  document.getElementById("log").innerHTML = message;
}

function newCustomer() {
  if (busy) {
    log("Selesaikan servis pelanggan sebelumnya terlebih dahulu!");
    return;
  }

  current = repairs[Math.floor(Math.random() * repairs.length)];
  let name = names[Math.floor(Math.random() * names.length)];

  document.getElementById("customer").innerHTML =
    "👤 Pelanggan: <b>" + name + "</b><br>" +
    "🏍️ Kendaraan: Sepeda Motor";

  document.getElementById("problem").innerHTML =
    "Keluhan pelanggan: <b>" + current.problem + "</b>";

  let options = [...repairs].sort(() => Math.random() - 0.5);

  document.getElementById("choices").innerHTML =
    "<p>Pilih tindakan perbaikan:</p>" +
    options.map(item =>
      `<button onclick="repair('${item.answer}')">
      🔧 ${item.answer}
      </button>`
    ).join("");

  busy = true;
  log(name + " datang ke bengkel. Silakan periksa motornya!");
}

function repair(answer) {
  if (!busy || !current) return;

  if (answer !== current.answer) {
    money -= 10000;
    reputation = Math.max(0, reputation - 1);
    update();

    log("❌ Diagnosis kurang tepat! Anda kehilangan Rp10.000 karena pemeriksaan ulang. Silakan coba lagi.");
    return;
  }

  if (money < current.cost) {
    log("⚠️ Uang tidak cukup untuk membeli suku cadang. Cari modal terlebih dahulu.");
    return;
  }

  money -= current.cost;
  money += current.price;
  reputation += 1;
  total++;

  let profit = current.price - current.cost;

  update();

  log(
    "✅ SERVIS BERHASIL!<br>" +
    "Komponen: " + current.answer + "<br>" +
    "Biaya suku cadang: Rp" + current.cost.toLocaleString("id-ID") + "<br>" +
    "Pembayaran pelanggan: Rp" + current.price.toLocaleString("id-ID") + "<br>" +
    "Keuntungan: Rp" + profit.toLocaleString("id-ID") +
    "<br><br>Terima kasih! Pelanggan puas dengan pelayanan Anda."
  );

  busy = false;
  current = null;

  document.getElementById("choices").innerHTML = "";
  document.getElementById("problem").innerText =
    "Motor telah selesai diperbaiki.";
  document.getElementById("customer").innerText =
    "Pelanggan telah meninggalkan bengkel.";
}

update();
</script>

</body>
</html>