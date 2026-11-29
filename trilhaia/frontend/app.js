const CHAVE = 'facens-demo'; // chave de demonstração (ver Limitações no README)
const $ = (s) => document.querySelector(s);
const esc = (v) => String(v ?? '').replace(/[&<>"']/g,
  (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const data = (v) => new Date(v).toLocaleString('pt-BR');

function aviso(texto) {
  const el = $('#aviso');
  el.textContent = texto;
  el.style.display = 'block';
  clearTimeout(aviso.t);
  aviso.t = setTimeout(() => (el.style.display = 'none'), 5000);
}

async function api(caminho, metodo = 'GET', corpo) {
  const r = await fetch('/api' + caminho, {
    method: metodo,
    headers: { 'Content-Type': 'application/json', 'X-API-Key': CHAVE },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });
  const texto = await r.text();
  let json = null;
  try { json = texto ? JSON.parse(texto) : null; } catch { /* resposta sem JSON */ }
  if (!r.ok) throw new Error(json?.detail || `Erro ${r.status}: não foi possível atender a requisição`);
  return json;
}

function tabela(el, titulos, linhas) {
  el.innerHTML = '<tr>' + titulos.map((t) => `<th>${t}</th>`).join('') + '</tr>' +
    linhas.map((l) => '<tr>' + l.map((c) => `<td>${esc(c)}</td>`).join('') + '</tr>').join('');
}

const selecionado = () => $('#colaborador').value;
const campos = (form) => Object.fromEntries(new FormData(form));

async function carregarColaboradores() {
  const lista = await api('/colaboradores');
  const atual = selecionado();
  $('#colaborador').innerHTML = lista.map((c) => `<option value="${esc(c.id)}">${esc(c.nome)}</option>`).join('');
  if (atual) $('#colaborador').value = atual;
  tabela($('#t-colaboradores'), ['Nome', 'E-mail', 'Cargo', 'Interesses'],
    lista.map((c) => [c.nome, c.email, c.cargo, c.interesses.join(', ')]));
}

async function carregarCursos() {
  const lista = await api('/cursos');
  tabela($('#t-cursos'), ['Título', 'Nível', 'Horas', 'Descrição'],
    lista.map((c) => [c.titulo, c.nivel, c.cargaHoraria, c.descricao]));
}

async function carregarHistorico() {
  if (!selecionado()) return;
  const lista = await api(`/colaboradores/${selecionado()}/classificacoes`);
  tabela($('#t-historico'), ['Data', 'Nível', 'Confiança', 'Nota', 'Modelo'],
    lista.map((c) => [data(c.criadaEm), c.nivel, (c.confianca * 100).toFixed(1) + '%', c.notaAvaliacao, c.versaoModelo]));
}

async function carregarPlanos() {
  if (!selecionado()) return;
  const lista = await api(`/colaboradores/${selecionado()}/planos`);
  $('#r-planos').innerHTML = lista.map((p) => `<b>${esc(data(p.criadoEm))}</b><pre>${esc(p.conteudo)}</pre>`).join('')
    || 'Nenhum plano registrado.';
}

async function carregarTreinamentos() {
  const lista = await api('/treinamentos');
  tabela($('#t-treinamentos'), ['ID', 'Status', 'Amostras', 'Acurácia', 'Mensagem', 'Atualizado'],
    lista.map((t) => [t.id.slice(0, 8), t.status, t.amostras, t.acuracia ?? '-', t.mensagem, data(t.atualizadoEm)]));
  try {
    const m = await api('/ml/modelo');
    $('#r-modelo').textContent = `Modelo em uso: ${m.versao} (acurácia ${m.acuracia})`;
  } catch {
    $('#r-modelo').textContent = 'Serviço de ML indisponível (solicitações continuam sendo aceitas).';
  }
}

function aoEnviar(seletor, acao) {
  $(seletor).addEventListener('submit', async (e) => {
    e.preventDefault();
    const botao = e.target.querySelector('button');
    botao.disabled = true;
    try { await acao(e.target); } catch (erro) { aviso(erro.message); }
    botao.disabled = false;
  });
}

aoEnviar('#f-colaborador', async (f) => {
  const d = campos(f);
  d.interesses = d.interesses.split(',');
  await api('/colaboradores', 'POST', d);
  f.reset();
  await carregarColaboradores();
  aviso('Colaborador cadastrado');
});

aoEnviar('#f-curso', async (f) => {
  const d = campos(f);
  d.cargaHoraria = Number(d.cargaHoraria);
  await api('/cursos', 'POST', d);
  f.reset();
  await carregarCursos();
  aviso('Curso cadastrado');
});

aoEnviar('#f-classificacao', async (f) => {
  const d = Object.fromEntries(Object.entries(campos(f)).map(([k, v]) => [k, Number(v)]));
  const r = await api(`/colaboradores/${selecionado()}/classificacoes`, 'POST', d);
  aviso(`Nível: ${r.nivel} (${(r.confianca * 100).toFixed(1)}%)`);
  await carregarHistorico();
});

aoEnviar('#f-recomendacao', async (f) => {
  const r = await api('/ia/recomendacoes', 'POST', { colaboradorId: selecionado(), ...campos(f) });
  $('#r-recomendacao').innerHTML =
    `<p><b>Nível:</b> ${esc(r.nivel)} | <b>Modo:</b> ${esc(r.modo)}</p>` +
    '<ul>' + r.cursos.map((c) => `<li><b>${esc(c.titulo)}</b> (${esc(c.nivel)}, ${esc(c.cargaHoraria)}h)</li>`).join('') +
    `</ul><p>${esc(r.justificativa)}</p><h3>Fontes recuperadas</h3><ul>` +
    r.fontes.map((t) => `<li><i>${esc(t.documento)}</i> (${t.relevancia.toFixed(2)}): ${esc(t.texto)}</li>`).join('') + '</ul>';
});

aoEnviar('#f-agente', async (f) => {
  const escopos = [...f.querySelectorAll('[name=escopo]:checked')].map((i) => i.value);
  const autorizacao = await api('/ia/autorizacoes', 'POST', { colaboradorId: selecionado(), escopos });
  try {
    const r = await api('/ia/orientacoes', 'POST', { autorizacaoId: autorizacao.id, objetivo: f.objetivo.value });
    $('#r-agente').innerHTML = `<p><b>Modo:</b> ${esc(r.modo)}</p><pre>${esc(r.resposta)}</pre><h3>Auditoria</h3><ul>` +
      r.auditoria.map((a) => `<li>${esc(a.ferramenta)}: ${a.permitido ? 'permitido' : 'NEGADO'}</li>`).join('') + '</ul>';
  } finally {
    await api(`/ia/autorizacoes/${autorizacao.id}`, 'DELETE'); // uso único
  }
  await carregarPlanos();
});

aoEnviar('#f-treinamento', async (f) => {
  await api('/treinamentos', 'POST', { amostras: Number(f.amostras.value) });
  aviso('Solicitação aceita');
  await carregarTreinamentos();
});

document.querySelectorAll('nav button').forEach((b) => b.addEventListener('click', () => {
  document.querySelectorAll('nav button, section').forEach((el) => el.classList.remove('ativa'));
  b.classList.add('ativa');
  $('#' + b.dataset.aba).classList.add('ativa');
}));

$('#colaborador').addEventListener('change', () => {
  Promise.all([carregarHistorico(), carregarPlanos()]).catch((e) => aviso(e.message));
});

async function iniciar() {
  try {
    await carregarColaboradores();
    await Promise.all([carregarCursos(), carregarHistorico(), carregarPlanos(), carregarTreinamentos()]);
  } catch {
    aviso('Aguardando os serviços iniciarem...');
    setTimeout(iniciar, 4000);
  }
}

iniciar();
setInterval(() => {
  if ($('#treinamentos').classList.contains('ativa')) carregarTreinamentos().catch(() => {});
}, 2000);
