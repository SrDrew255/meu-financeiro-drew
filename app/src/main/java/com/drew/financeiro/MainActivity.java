package com.drew.financeiro;

import android.app.Activity;
import android.app.Dialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.TranslateAnimation;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.content.Intent;
import android.text.InputType;
import android.speech.RecognizerIntent;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends Activity {
    private static final int PEDIDO_VOZ = 7401;

    // Identidade visual DREW: tons naturais, suaves e de alto conforto visual.
    int fundo = Color.rgb(247,246,242);
    int card = Color.rgb(255,255,255);
    int card2 = Color.rgb(240,239,234);
    int verde = Color.rgb(105,128,112);
    int vermelho = Color.rgb(185,132,125);
    int branco = Color.rgb(48,49,46);
    int cinza = Color.rgb(125,125,118);
    int azul = Color.rgb(130,153,164);
    int roxo = Color.rgb(157,143,163);
    int laranja = Color.rgb(190,165,126);

    LinearLayout painel, historicoLista, listaCategorias;
    TextView totalDespesasTexto, entradasTexto,
        despesasTexto, saldoTexto, pendentesTexto,
        pagasTexto, rendaTexto, imprevistosTexto;
    TextView rendaTopoTexto, disponivelTopoTexto,
        ultimaRetiradaTexto;
    View ancoraInicio, ancoraMovimentos, ancoraPlanejamento, ancoraContas;

    GraficoCategorias graficoCategorias;
    GraficoMensal graficoMensal;

    Banco banco;
    SharedPreferences preferencias;

    String mesAtual, mesNome;

    String[] categorias = {
        "Cartão de crédito", "Mercado", "Água", "Luz",
        "Delivery", "Aluguel", "Internet", "Telefone",
        "Transporte", "Combustível", "Farmácia",
        "Assinaturas", "Lazer", "Gastos fixos mensais",
        "Outros gastos"
    };

    String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(
            new Locale("pt","BR")
        ).format(valor);
    }

    int dp(int valor) {
        return (int)(valor * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable forma(int cor,int raio) {
        GradientDrawable f = new GradientDrawable();
        f.setColor(cor);
        f.setCornerRadius(dp(raio));
        return f;
    }

    GradientDrawable formaBorda(int cor,int borda,int raio) {
        GradientDrawable f = forma(cor,raio);
        f.setStroke(dp(1),borda);
        return f;
    }

    GradientDrawable formaSuperior(int cor,int raio) {
        GradientDrawable f = new GradientDrawable();
        f.setColor(cor);
        f.setCornerRadii(new float[]{
            dp(28),dp(28),dp(28),dp(28),
            0,0,0,0
        });
        f.setStroke(dp(1),Color.rgb(228,232,224));
        return f;
    }

    String dataHoje() {
        return new SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        ).format(new Date());
    }

    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);

        SharedPreferences sessao = getSharedPreferences(
            "financeiro_auth",
            MODE_PRIVATE
        );

        if (!sessao.getBoolean("logado", false)) {
            Intent intent = new Intent(
                MainActivity.this,
                AuthActivity.class
            );
            startActivity(intent);
            finish();
            return;
        }

        getWindow().setStatusBarColor(fundo);
        getWindow().setNavigationBarColor(fundo);

        preferencias = getSharedPreferences(
            "financeiro_config",MODE_PRIVATE
        );

        Calendar calendario = Calendar.getInstance();

        mesAtual = new SimpleDateFormat(
            "yyyy-MM",Locale.getDefault()
        ).format(calendario.getTime());

        mesNome = new SimpleDateFormat(
            "MMMM yyyy",new Locale("pt","BR")
        ).format(calendario.getTime());

        banco = new Banco();

        montarTela();
        atualizar();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(banco != null && saldoTexto != null) atualizar();
    }

    // ==========================================
    // PAINEL PRINCIPAL
    // ==========================================

    void montarTela() {
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(fundo);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(fundo);

        painel = new LinearLayout(this);
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(dp(20),dp(22),dp(20),dp(28));

        scroll.addView(painel);
        raiz.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout cabecalho = new LinearLayout(this);
        cabecalho.setGravity(Gravity.CENTER_VERTICAL);
        cabecalho.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(cabecalho);

        LinearLayout marca = new LinearLayout(this);
        marca.setGravity(Gravity.CENTER);
        marca.setBackground(formaBorda(Color.rgb(232,239,232),
            Color.rgb(218,227,216),16));
        cabecalho.addView(marca,new LinearLayout.LayoutParams(dp(48),dp(48)));

        TextView icone = texto("DW",18,verde);
        icone.setGravity(Gravity.CENTER);
        marca.addView(icone);

        LinearLayout nomeApp = new LinearLayout(this);
        nomeApp.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams nomeP =
            new LinearLayout.LayoutParams(0,-2,1);
        nomeP.setMargins(dp(11),0,0,0);
        cabecalho.addView(nomeApp,nomeP);

        nomeApp.addView(texto("Meu Financeiro",20,branco));
        nomeApp.addView(texto("DREW • CONTROLE FINANCEIRO",10,cinza));

        TextView config = texto("⚙",24,cinza);
        config.setGravity(Gravity.CENTER);
        config.setBackground(forma(card,14));
        cabecalho.addView(config,new LinearLayout.LayoutParams(dp(44),dp(44)));
        config.setOnClickListener(v -> editarRendaMensal());

        espaco(18);
        painel.addView(texto("SEU DINHEIRO, SOB CONTROLE",11,verde));
        painel.addView(texto("Visão geral",23,branco));

        espaco(12);

        LinearLayout saldoPrincipal = criarCard();
        ancoraInicio = saldoPrincipal;
        saldoPrincipal.setBackground(
            formaBorda(Color.rgb(233,240,233),Color.rgb(218,228,218),25)
        );
        saldoPrincipal.setPadding(
            dp(20),dp(16),dp(20),dp(18)
        );
        painel.addView(saldoPrincipal);

        saldoPrincipal.addView(texto("DISPONÍVEL PARA GASTAR",12,Color.rgb(91,112,99)));
        disponivelTopoTexto = texto("R$ 0,00",32,branco);
        disponivelTopoTexto.setPadding(dp(4),dp(2),dp(4),dp(9));
        saldoPrincipal.addView(disponivelTopoTexto);

        View linhaSaldo = new View(this);
        linhaSaldo.setBackgroundColor(Color.rgb(218,228,218));
        LinearLayout.LayoutParams linhaSaldoP =
            new LinearLayout.LayoutParams(-1,dp(1));
        linhaSaldoP.setMargins(0,dp(5),0,dp(9));
        saldoPrincipal.addView(linhaSaldo,linhaSaldoP);

        saldoPrincipal.addView(texto("RENDA MENSAL",11,Color.rgb(105,121,109)));
        rendaTopoTexto = texto("R$ 0,00",18,branco);
        saldoPrincipal.addView(rendaTopoTexto);

        ultimaRetiradaTexto = texto(
            "Última despesa: nenhuma neste mês",11,Color.rgb(105,121,109)
        );
        saldoPrincipal.addView(ultimaRetiradaTexto);

        Button editarSalarioTopo = botaoVisual("EDITAR RENDA");
        editarSalarioTopo.setBackground(forma(Color.rgb(220,231,220),14));
        editarSalarioTopo.setTextColor(Color.rgb(75,104,86));
        saldoPrincipal.addView(editarSalarioTopo);
        editarSalarioTopo.setOnClickListener(v -> editarRendaMensal());

        saldoPrincipal.addView(texto(
            mesNome.toUpperCase(new Locale("pt","BR")),
            10,Color.rgb(105,121,109)
        ));

        espaco(18);
        painel.addView(texto("ENTRADAS E SAÍDAS",15,branco));
        painel.addView(texto(
            "Veja o movimento do seu dinheiro neste mês",12,cinza
        ));
        espaco(6);

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(linha);

        LinearLayout receitaCard = criarCard();
        receitaCard.setBackground(formaBorda(
            Color.rgb(239,242,237),Color.rgb(218,227,216),20
        ));
        receitaCard.setPadding(dp(14),dp(14),dp(10),dp(14));

        LinearLayout.LayoutParams p1 =
            new LinearLayout.LayoutParams(0,-2,1);
        p1.setMargins(0,0,dp(6),0);
        linha.addView(receitaCard,p1);

        receitaCard.addView(texto("↑ RECEITAS",12,verde));
        entradasTexto = texto("R$ 0,00",18,branco);
        receitaCard.addView(entradasTexto);

        LinearLayout despesaCard = criarCard();
        despesaCard.setBackground(formaBorda(
            Color.rgb(247,239,236),Color.rgb(235,222,216),20
        ));
        despesaCard.setPadding(dp(14),dp(14),dp(10),dp(14));

        LinearLayout.LayoutParams p2 =
            new LinearLayout.LayoutParams(0,-2,1);
        p2.setMargins(dp(6),0,0,0);
        linha.addView(despesaCard,p2);

        despesaCard.addView(texto("↓ DESPESAS",12,vermelho));
        despesasTexto = texto("R$ 0,00",18,branco);
        despesaCard.addView(despesasTexto);

        totalDespesasTexto = despesasTexto;

        espaco(18);

        painel.addView(texto("ACESSO RÁPIDO",16,branco));

        LinearLayout atalhos = new LinearLayout(this);
        atalhos.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(atalhos);

        adicionarAtalho(atalhos,"＋","Nova\nDespesa",verde,
            () -> adicionar(false));

        adicionarAtalho(atalhos,"＋","Nova\nReceita",azul,
            () -> adicionar(true));

        adicionarAtalho(atalhos,"▥","Relatórios",roxo,
            () -> abrirRelatorios());

        adicionarAtalho(atalhos,"▣","Contas",laranja,
            () -> verContas());

        Button lancarVoz = botaoVisual("🎙 LANÇAR GASTO POR VOZ");
        lancarVoz.setBackground(formaBorda(Color.rgb(232,239,232),
            Color.rgb(205,220,207),16));
        lancarVoz.setTextColor(Color.rgb(75,104,86));
        painel.addView(lancarVoz);
        lancarVoz.setOnClickListener(v -> iniciarLancamentoVoz());

        espaco(18);

        painel.addView(texto("CATEGORIAS DE GASTOS",17,branco));
        painel.addView(texto(
            "Veja para onde seu dinheiro está indo neste mês",12,cinza
        ));

        LinearLayout envelopesCard = criarCard();
        envelopesCard.setPadding(dp(14),dp(12),dp(14),dp(12));
        painel.addView(envelopesCard);

        listaCategorias = new LinearLayout(this);
        listaCategorias.setOrientation(LinearLayout.VERTICAL);
        envelopesCard.addView(listaCategorias);

        espaco(20);

        // ASSISTENTE VIRTUAL DREW
        LinearLayout assistenteCard = criarCard();
        assistenteCard.setOrientation(LinearLayout.VERTICAL);
        assistenteCard.setPadding(dp(15),dp(14),dp(15),dp(14));
        assistenteCard.setBackground(
            formaBorda(Color.rgb(239,242,237),Color.rgb(218,227,216),20)
        );
        painel.addView(assistenteCard);

        assistenteCard.addView(texto(
            "✦ ASSISTENTE VIRTUAL DREW",
            16, verde
        ));

        espaco(5);

        assistenteCard.addView(texto(
            "Analise seus gastos, veja previsões e receba dicas para cuidar melhor do seu dinheiro.",
            13, cinza
        ));

        espaco(10);

        Button abrirAssistenteBotao = botaoVisual("ABRIR ASSISTENTE");
        assistenteCard.addView(abrirAssistenteBotao);

        abrirAssistenteBotao.setOnClickListener(v -> abrirAssistente());

        espaco(20);

        // Resumo mensal
        painel.addView(texto("RESUMO DO MÊS",19,branco));

        painel.addView(texto(
            "Acompanhe suas movimentações",12,cinza
        ));

        LinearLayout resumo = criarCard();
        resumo.setPadding(dp(15),dp(12),dp(15),dp(12));
        painel.addView(resumo);

        resumo.addView(texto("Receitas recebidas",12,cinza));
        TextView rendaResumo = texto("R$ 0,00",17,verde);
        resumo.addView(rendaResumo);

        resumo.addView(texto("Total de despesas",12,cinza));
        TextView despesaResumo = texto("R$ 0,00",17,vermelho);
        resumo.addView(despesaResumo);

        resumo.addView(texto("Saldo geral do mês",12,cinza));
        saldoTexto = texto("R$ 0,00",17,branco);
        resumo.addView(saldoTexto);

        resumo.addView(texto("Renda mensal cadastrada",12,cinza));
        rendaTexto = texto("R$ 0,00",17,branco);
        resumo.addView(rendaTexto);

        Button editarRenda = botaoVisual("EDITAR RENDA MENSAL");
        resumo.addView(editarRenda);
        editarRenda.setOnClickListener(v -> editarRendaMensal());

        resumo.setTag(new TextView[]{
            rendaResumo,despesaResumo
        });

        espaco(15);

        painel.addView(texto("GASTOS POR CATEGORIA",18,branco));
        painel.addView(texto(
            "Distribuição das despesas deste mês",12,cinza
        ));

        LinearLayout graficoCard = criarCard();
        graficoCard.setPadding(dp(10),dp(12),dp(10),dp(12));
        painel.addView(graficoCard);

        graficoCategorias = new GraficoCategorias();
        graficoCategorias.setLayoutParams(
            new LinearLayout.LayoutParams(-1,dp(245))
        );
        graficoCard.addView(graficoCategorias);

        espaco(18);

        espaco(15);

        LinearLayout imprevistoCard = criarCard();
        ancoraPlanejamento = imprevistoCard;
        imprevistoCard.setPadding(dp(15),dp(14),dp(15),dp(14));
        painel.addView(imprevistoCard);

        imprevistoCard.addView(texto(
            "⚠ TOTAL DE IMPREVISTOS NO MÊS",13,roxo
        ));

        imprevistosTexto = texto("R$ 0,00",22,branco);
        imprevistoCard.addView(imprevistosTexto);

        Button verImp = botaoVisual("VER HISTÓRICO DE IMPREVISTOS");
        imprevistoCard.addView(verImp);
        verImp.setOnClickListener(v -> verImprevistos());

        espaco(20);

        painel.addView(texto("EVOLUÇÃO FINANCEIRA",18,branco));
        painel.addView(texto(
            "Comparação de receitas e despesas",12,cinza
        ));

        LinearLayout mensalCard = criarCard();
        mensalCard.setPadding(dp(10),dp(12),dp(10),dp(12));
        painel.addView(mensalCard);

        graficoMensal = new GraficoMensal();
        graficoMensal.setLayoutParams(
            new LinearLayout.LayoutParams(-1,dp(220))
        );
        mensalCard.addView(graficoMensal);

        espaco(20);

        painel.addView(texto("CONTAS E COMPROMISSOS",18,branco));
        painel.addView(texto(
            "Acompanhe o que falta pagar e o que já foi quitado",12,cinza
        ));

        LinearLayout contasLinha = new LinearLayout(this);
        ancoraContas = contasLinha;
        contasLinha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(contasLinha);

        LinearLayout pendenteCard = criarCard();
        pendenteCard.setBackground(formaBorda(
            Color.rgb(239,242,242),Color.rgb(220,229,228),18
        ));
        pendenteCard.setPadding(dp(12),dp(12),dp(12),dp(12));

        LinearLayout.LayoutParams cp1 =
            new LinearLayout.LayoutParams(0,-2,1);
        cp1.setMargins(0,0,dp(6),0);
        contasLinha.addView(pendenteCard,cp1);

        pendenteCard.addView(texto("PENDENTES",11,azul));
        pendentesTexto = texto("R$ 0,00",16,branco);
        pendenteCard.addView(pendentesTexto);

        LinearLayout pagaCard = criarCard();
        pagaCard.setBackground(formaBorda(
            Color.rgb(239,242,237),Color.rgb(218,227,216),18
        ));
        pagaCard.setPadding(dp(12),dp(12),dp(12),dp(12));

        LinearLayout.LayoutParams cp2 =
            new LinearLayout.LayoutParams(0,-2,1);
        cp2.setMargins(dp(6),0,0,0);
        contasLinha.addView(pagaCard,cp2);

        pagaCard.addView(texto("PAGAS",11,verde));
        pagasTexto = texto("R$ 0,00",16,branco);
        pagaCard.addView(pagasTexto);

        Button abrirContas = botaoVisual("VER CONTAS A PAGAR");
        painel.addView(abrirContas);
        abrirContas.setOnClickListener(v -> verContas());

        Button novaConta = botaoVisual("＋ CADASTRAR CONTA");
        painel.addView(novaConta);
        novaConta.setOnClickListener(v -> cadastrarConta());

        espaco(20);

        painel.addView(texto("MOVIMENTAÇÕES",18,branco));
        painel.addView(texto(
            "Últimos lançamentos da sua conta",12,cinza
        ));

        historicoLista = new LinearLayout(this);
        ancoraMovimentos = historicoLista;
        historicoLista.setOrientation(LinearLayout.VERTICAL);
        painel.addView(historicoLista);

        espaco(10);

        Button novaDespesa = botaoVisual("－ ADICIONAR DESPESA");
        painel.addView(novaDespesa);
        novaDespesa.setOnClickListener(v -> adicionar(false));

        Button novaReceita = botaoVisual("＋ ADICIONAR RECEITA");
        painel.addView(novaReceita);
        novaReceita.setOnClickListener(v -> adicionar(true));

        Button novoImprevisto = botaoVisual("⚠ REGISTRAR IMPREVISTO");
        novoImprevisto.setBackground(forma(roxo,16));
        painel.addView(novoImprevisto);
        novoImprevisto.setOnClickListener(v -> adicionarImprevisto());

        Button sairConta = botaoVisual("SAIR DA CONTA");
        sairConta.setTextColor(vermelho);
        painel.addView(sairConta);
        sairConta.setOnClickListener(v -> confirmarSaida());

        LinearLayout navegacao = new LinearLayout(this);
        navegacao.setOrientation(LinearLayout.HORIZONTAL);
        navegacao.setGravity(Gravity.CENTER);
        navegacao.setPadding(dp(8),dp(8),dp(8),dp(8));
        navegacao.setBackground(formaBorda(card,Color.rgb(228,232,224),18));
        navegacao.setElevation(dp(8));
        raiz.addView(navegacao,new LinearLayout.LayoutParams(-1,dp(68)));

        adicionarItemNavegacao(navegacao,"⌂","Início",
            () -> scroll.smoothScrollTo(0,0));
        adicionarItemNavegacao(navegacao,"↕","Movimentos",
            () -> rolarAte(scroll,ancoraMovimentos));
        adicionarItemNavegacao(navegacao,"◷","Planejar",
            () -> rolarAte(scroll,ancoraPlanejamento));
        adicionarItemNavegacao(navegacao,"▤","Contas",
            () -> rolarAte(scroll,ancoraContas));

        setContentView(raiz);
    }

    void adicionarItemNavegacao(LinearLayout barra,String icone,
        String nome,Runnable acao) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(3),dp(3),dp(3),dp(3));
        barra.addView(item,new LinearLayout.LayoutParams(0,-1,1));

        TextView simbolo = texto(icone,21,verde);
        simbolo.setGravity(Gravity.CENTER);
        item.addView(simbolo);

        TextView rotulo = texto(nome,10,cinza);
        rotulo.setGravity(Gravity.CENTER);
        item.addView(rotulo);

        item.setOnClickListener(v -> acao.run());
    }

    void rolarAte(ScrollView scroll,View destino) {
        if(destino == null) return;
        scroll.post(() -> scroll.smoothScrollTo(
            0,destino.getTop()
        ));
    }

    void atualizarCategorias() {
        if(listaCategorias == null) return;
        listaCategorias.removeAllViews();

        Cursor c = banco.getReadableDatabase().rawQuery(
            "SELECT categoria,SUM(valor) FROM movimentacoes " +
            "WHERE tipo=0 AND data LIKE ? " +
            "GROUP BY categoria ORDER BY SUM(valor) DESC LIMIT 5",
            new String[]{mesAtual+"%"}
        );

        ArrayList<String> nomes = new ArrayList<>();
        ArrayList<Double> valores = new ArrayList<>();
        double maior = 0;

        while(c.moveToNext()) {
            String nome = c.isNull(0) ? "Outros gastos" : c.getString(0);
            double valor = c.getDouble(1);
            nomes.add(nome);
            valores.add(valor);
            if(valor > maior) maior = valor;
        }
        c.close();

        if(nomes.isEmpty()) {
            listaCategorias.addView(texto(
                "Seus gastos por categoria aparecerão aqui.",
                13,cinza
            ));
            return;
        }

        for(int i=0;i<nomes.size();i++) {
            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.VERTICAL);
            linha.setPadding(0,dp(5),0,dp(7));
            listaCategorias.addView(linha);

            LinearLayout topo = new LinearLayout(this);
            topo.setGravity(Gravity.CENTER_VERTICAL);
            topo.setOrientation(LinearLayout.HORIZONTAL);
            linha.addView(topo);

            TextView posicao = texto(String.valueOf(i+1),10,verde);
            posicao.setGravity(Gravity.CENTER);
            posicao.setBackground(forma(Color.rgb(232,239,232),18));
            LinearLayout.LayoutParams posicaoP =
                new LinearLayout.LayoutParams(dp(26),dp(26));
            posicaoP.setMargins(0,0,dp(8),0);
            topo.addView(posicao,posicaoP);

            TextView nome = texto(nomes.get(i),13,branco);
            topo.addView(nome,new LinearLayout.LayoutParams(0,-2,1));
            TextView totalCategoria = texto(dinheiro(valores.get(i)),12,verde);
            totalCategoria.setGravity(Gravity.CENTER_VERTICAL);
            topo.addView(totalCategoria);

            FrameLayout trilho = new FrameLayout(this);
            trilho.setBackground(forma(card2,8));
            LinearLayout.LayoutParams trilhoP =
                new LinearLayout.LayoutParams(-1,dp(7));
            trilhoP.setMargins(0,dp(5),0,0);
            linha.addView(trilho,trilhoP);

            View preenchimento = new View(this);
            preenchimento.setBackground(forma(verde,8));
            trilho.addView(preenchimento,
                new FrameLayout.LayoutParams(dp(8),-1,Gravity.LEFT));
            final double valorBarra = valores.get(i);
            final double maiorBarra = maior;
            trilho.post(() -> {
                int larguraDisponivel = trilho.getWidth();
                int larguraBarra = maiorBarra <= 0 ? 0 :
                    (int)(larguraDisponivel * valorBarra / maiorBarra);
                FrameLayout.LayoutParams barraP =
                    new FrameLayout.LayoutParams(
                        Math.min(larguraDisponivel,
                            Math.max(dp(8),larguraBarra)),
                        -1,Gravity.LEFT
                    );
                preenchimento.setLayoutParams(barraP);
            });
        }
    }

    private void confirmarSaida() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Sair da conta")
            .setMessage("Deseja realmente sair? Seus registros financeiros continuarão salvos neste aparelho.")
            .setNegativeButton("CANCELAR", null)
            .setPositiveButton("SAIR", (dialog, which) -> {
                getSharedPreferences(
                    "financeiro_auth", MODE_PRIVATE
                ).edit().remove("logado").apply();

                Intent intent = new Intent(
                    MainActivity.this, AuthActivity.class
                );
                intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                );
                startActivity(intent);
                finish();
            })
            .show();
    }

void abrirAssistente() {
    LinearLayout tela = new LinearLayout(this);
    tela.setOrientation(LinearLayout.VERTICAL);
    tela.setBackgroundColor(fundo);
    tela.setPadding(dp(14),dp(12),dp(14),dp(12));

    LinearLayout topo = new LinearLayout(this);
    topo.setGravity(Gravity.CENTER_VERTICAL);
    topo.setOrientation(LinearLayout.HORIZONTAL);

    TextView titulo = texto("✦ DREW ASSISTENTE",18,verde);
    topo.addView(titulo,new LinearLayout.LayoutParams(
        0,dp(45),1
    ));

    Button voltar = botaoVisual("VOLTAR");
    topo.addView(voltar);

    tela.addView(topo);

    TextView status = texto(
        "● Assistente local conectado aos seus dados",
        11,verde
    );
    status.setPadding(dp(10),dp(7),dp(10),dp(7));
    status.setBackground(forma(Color.rgb(232,239,232),18));
    tela.addView(status);

    View separadorTopo = new View(this);
    tela.addView(separadorTopo,new LinearLayout.LayoutParams(1,dp(10)));

    ScrollView rolagem = new ScrollView(this);
    LinearLayout mensagens = new LinearLayout(this);
    mensagens.setOrientation(LinearLayout.VERTICAL);
    rolagem.addView(mensagens);

    LinearLayout.LayoutParams area = new LinearLayout.LayoutParams(
        -1,0,1
    );
    tela.addView(rolagem,area);

    TextView boasVindas = texto(
        "Olá! Sou o Assistente DREW. 👋\n\n" +
        "Posso ajudar você a entender suas finanças.\n\n" +
        "Experimente perguntar:\n" +
        "• Quanto gastei este mês?\n" +
        "• Quanto sobrou do meu salário?\n" +
        "• Qual foi meu maior gasto?\n" +
        "• Como posso economizar?",
        14,branco
    );

    boasVindas.setPadding(dp(14),dp(14),dp(14),dp(14));
    boasVindas.setBackground(formaBorda(card,Color.rgb(228,232,224),18));
    mensagens.addView(boasVindas);

    View separadorBoasVindas = new View(this);
    mensagens.addView(separadorBoasVindas,
        new LinearLayout.LayoutParams(1,dp(10))
    );

    LinearLayout entrada = new LinearLayout(this);
    entrada.setOrientation(LinearLayout.HORIZONTAL);
    entrada.setGravity(Gravity.CENTER_VERTICAL);

    EditText campoMensagem = campo(
        "Digite sua mensagem...",
        InputType.TYPE_CLASS_TEXT |
        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
    );
    entrada.addView(campoMensagem,new LinearLayout.LayoutParams(
        0,dp(52),1
    ));

    Button enviar = botaoVisual("ENVIAR");
    entrada.addView(enviar);

    entrada.setPadding(dp(6),dp(6),dp(6),dp(6));
    entrada.setBackground(formaBorda(card,Color.rgb(228,232,224),18));
    tela.addView(entrada);

    Dialog janela = new Dialog(this);
    janela.setContentView(tela);

    Window w = janela.getWindow();
    if(w != null) {
        w.setBackgroundDrawableResource(android.R.color.transparent);
        w.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        );
    }

    voltar.setOnClickListener(v -> janela.dismiss());

    enviar.setOnClickListener(v -> {
        String pergunta = campoMensagem.getText().toString().trim();

        if(pergunta.isEmpty()) {
            mensagem("Digite uma mensagem.");
            return;
        }

        TextView usuario = texto("Você: " + pergunta,14,branco);
        usuario.setPadding(dp(12),dp(10),dp(12),dp(10));
        usuario.setBackground(forma(Color.rgb(232,239,232),16));
        LinearLayout.LayoutParams usuarioP =
            new LinearLayout.LayoutParams(-1,-2);
        usuarioP.setMargins(dp(24),dp(3),0,dp(5));
        mensagens.addView(usuario,usuarioP);

        String resposta = responderAssistente(pergunta);

        TextView assistente = texto(
            "DREW: " + resposta,14,verde
        );
        assistente.setPadding(dp(12),dp(10),dp(12),dp(10));
        assistente.setBackground(formaBorda(card,Color.rgb(228,232,224),16));
        LinearLayout.LayoutParams assistenteP =
            new LinearLayout.LayoutParams(-1,-2);
        assistenteP.setMargins(0,dp(3),dp(24),dp(5));
        mensagens.addView(assistente,assistenteP);

        View separadorMensagem = new View(this);
        mensagens.addView(separadorMensagem,
            new LinearLayout.LayoutParams(1,dp(8))
        );

        campoMensagem.setText("");
        rolagem.post(() -> rolagem.fullScroll(View.FOCUS_DOWN));
    });

    janela.show();

    if(janela.getWindow() != null) {
        janela.getWindow().setBackgroundDrawableResource(
            android.R.color.transparent
        );
        janela.getWindow().setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT
        );
    }
}

String responderAssistente(String pergunta) {

    String q = pergunta.toLowerCase(Locale.ROOT);

    SQLiteDatabase db = banco.getReadableDatabase();

    double receitas = 0;
    double despesas = 0;
    double salario = preferencias.getFloat("renda_mensal", 0);

    Cursor c = db.rawQuery(
        "SELECT " +
        "SUM(CASE WHEN tipo=1 THEN valor ELSE 0 END), " +
        "SUM(CASE WHEN tipo=0 THEN valor ELSE 0 END) " +
        "FROM movimentacoes WHERE data LIKE ?",
        new String[]{mesAtual + "%"}
    );

    if (c.moveToFirst()) {
        receitas = c.isNull(0) ? 0 : c.getDouble(0);
        despesas = c.isNull(1) ? 0 : c.getDouble(1);
    }
    c.close();

    double restante = salario - despesas;

    if (q.contains("gastei") ||
        q.contains("despesas") ||
        q.contains("gasto")) {

        return "Neste mês, suas despesas somam " +
            dinheiro(despesas) + ".";
    }

    if (q.contains("salario") ||
        q.contains("sobrou") ||
        q.contains("restante")) {

        return "Seu salário cadastrado é " +
            dinheiro(salario) +
            ". Você gastou " + dinheiro(despesas) +
            " e ainda tem " + dinheiro(restante) +
            " disponíveis do salário.";
    }

    if (q.contains("receita") ||
        q.contains("entrada") ||
        q.contains("entrou")) {

        return "Suas receitas registradas neste mês somam " +
            dinheiro(receitas) + ".";
    }

    if (q.contains("saldo")) {

        double saldo = receitas - despesas;

        return "O saldo das movimentações registradas é " +
            dinheiro(saldo) + ".";
    }

    if (q.contains("maior gasto") ||
        q.contains("categoria") ||
        q.contains("onde gasto")) {

        Cursor categoria = db.rawQuery(
            "SELECT categoria, SUM(valor) FROM movimentacoes " +
            "WHERE tipo=0 AND data LIKE ? " +
            "GROUP BY categoria ORDER BY SUM(valor) DESC LIMIT 1",
            new String[]{mesAtual + "%"}
        );

        String resposta;

        if (categoria.moveToFirst()) {
            resposta = "Sua categoria com maior gasto é " +
                categoria.getString(0) +
                ", totalizando " +
                dinheiro(categoria.getDouble(1)) + ".";
        } else {
            resposta = "Ainda não encontrei despesas registradas neste mês.";
        }

        categoria.close();
        return resposta;
    }

    if (q.contains("economizar") ||
        q.contains("economia") ||
        q.contains("dica")) {

        return "Minha dica: acompanhe principalmente suas " +
            "categorias com maiores despesas. " +
            "Defina um limite mensal e evite gastos desnecessários. " +
            "Atualmente, suas despesas somam " +
            dinheiro(despesas) + ".";
    }

    return "Olá! Sou o DREW ASSISTENTE. Posso consultar suas finanças. " +
        "Experimente perguntar:\n\n" +
        "• Quanto gastei este mês?\n" +
        "• Quanto sobrou do salário?\n" +
        "• Quanto recebi?\n" +
        "• Qual meu saldo?\n" +
        "• Onde gasto mais?\n" +
        "• Como posso economizar?";
}

    void adicionarAtalho(
        LinearLayout linha,String simbolo,String nome,
        int cor,Runnable acao
    ) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setPadding(dp(5),dp(10),dp(5),dp(10));
        item.setBackground(forma(
            cor == verde ? Color.rgb(232,239,232):
            cor == azul ? Color.rgb(231,238,238):
            cor == roxo ? Color.rgb(239,237,239):
            Color.rgb(244,239,228),18));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(0,dp(96),1);
        p.setMargins(dp(3),0,dp(3),0);
        linha.addView(item,p);

        TextView icon = texto(simbolo,27,cor);
        icon.setGravity(Gravity.CENTER);
        item.addView(icon);

        TextView label = texto(nome,12,branco);
        label.setGravity(Gravity.CENTER);
        item.addView(label);

        item.setOnClickListener(v -> acao.run());
    }

    LinearLayout criarCard() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(formaBorda(card,Color.rgb(228,232,224),22));
        c.setElevation(dp(1));
        return c;
    }

    TextView texto(String valor,int tamanho,int cor) {
        TextView t = new TextView(this);
        t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        t.setTypeface(null,Typeface.BOLD);
        t.setPadding(dp(4),dp(5),dp(4),dp(5));
        return t;
    }

    void espaco(int altura) {
        View v = new View(this);
        v.setLayoutParams(
            new LinearLayout.LayoutParams(1,dp(altura))
        );
        painel.addView(v);
    }

    Button botaoVisual(String nome) {
        Button b = new Button(this);
        b.setText(nome);
        b.setTextColor(branco);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setTypeface(null,Typeface.BOLD);
        b.setBackground(forma(card2,15));
        b.setMinHeight(dp(48));
        return b;
    }

    // ==========================================
    // JANELA FLUTUANTE INFERIOR - BOTTOM SHEET
    // ==========================================

    Dialog criarJanela(
        String titulo,String subtitulo,View conteudo,
        String textoAcao,Runnable acao
    ) {
        Dialog dialog = new Dialog(this);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(dp(20),dp(10),dp(20),dp(20));
        raiz.setBackground(formaSuperior(fundo,28));

        // Alça superior
        LinearLayout centro = new LinearLayout(this);
        centro.setGravity(Gravity.CENTER);
        raiz.addView(centro);

        View alca = new View(this);
        alca.setBackground(forma(Color.rgb(125,139,128),10));
        centro.addView(alca,new LinearLayout.LayoutParams(
            dp(48),dp(5)
        ));

        View esp = new View(this);
        raiz.addView(esp,new LinearLayout.LayoutParams(1,dp(17)));

        TextView tituloView = texto(titulo,23,branco);
        tituloView.setPadding(0,dp(5),0,dp(2));
        raiz.addView(tituloView);

        if(subtitulo != null && !subtitulo.isEmpty()) {
            TextView sub = texto(subtitulo,12,cinza);
            sub.setTypeface(null,Typeface.NORMAL);
            raiz.addView(sub);
        }

        View esp2 = new View(this);
        raiz.addView(esp2,new LinearLayout.LayoutParams(1,dp(13)));

        if(conteudo != null) {
            ScrollView scroll = new ScrollView(this);
            scroll.setFillViewport(false);
            scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            scroll.addView(conteudo);
            raiz.addView(scroll,new LinearLayout.LayoutParams(
                -1,-2
            ));
        }

        View esp3 = new View(this);
        raiz.addView(esp3,new LinearLayout.LayoutParams(1,dp(12)));

        if(textoAcao != null && !textoAcao.isEmpty()) {
            Button principal = new Button(this);
            principal.setText(textoAcao);
            principal.setTextColor(branco);
            principal.setTextSize(15);
            principal.setAllCaps(false);
            principal.setTypeface(null,Typeface.BOLD);
            principal.setBackground(forma(verde,18));
            principal.setMinHeight(dp(55));
            raiz.addView(principal,new LinearLayout.LayoutParams(
                -1,dp(55)
            ));

            principal.setOnClickListener(v -> {
                if(acao != null) acao.run();
            });
        }

        Button fechar = new Button(this);
        fechar.setText("Cancelar / Fechar");
        fechar.setTextColor(cinza);
        fechar.setTextSize(14);
        fechar.setAllCaps(false);
        fechar.setBackgroundColor(Color.TRANSPARENT);
        raiz.addView(fechar,new LinearLayout.LayoutParams(
            -1,dp(48)
        ));

        fechar.setOnClickListener(v -> dialog.dismiss());

        dialog.setContentView(raiz);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        Window janela = dialog.getWindow();
        if(janela != null) {
            janela.setBackgroundDrawableResource(
                android.R.color.transparent
            );
            janela.setDimAmount(0.68f);
            janela.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            janela.setGravity(Gravity.BOTTOM);
            janela.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            );
        }

        dialog.setOnShowListener(v -> {
            Window w = dialog.getWindow();
            if(w != null) {
                w.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
                );
            }

            TranslateAnimation anim = new TranslateAnimation(
                0,0,dp(500),0
            );
            anim.setDuration(280);
            raiz.startAnimation(anim);
        });

        dialog.show();

        if(janela != null) {
            janela.setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            );
            janela.setGravity(Gravity.BOTTOM);
        }

        return dialog;
    }

    LinearLayout criarConteudo() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(0,dp(4),0,dp(4));
        return l;
    }

    EditText campo(String dica,int tipo) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setTextColor(branco);
        e.setHintTextColor(cinza);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setInputType(tipo);
        e.setPadding(dp(15),dp(12),dp(15),dp(12));
        e.setBackground(formaBorda(card2,
            Color.rgb(213,220,213),15));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,dp(57));
        p.setMargins(0,dp(5),0,dp(9));
        e.setLayoutParams(p);
        return e;
    }

    Spinner criarSpinner(String[] itens) {
        Spinner s = new Spinner(this);
        ArrayAdapter<String> adapter =
            new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                itens
            );
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        );
        s.setAdapter(adapter);
        s.setBackground(formaBorda(card2,
            Color.rgb(213,220,213),15));
        s.setPadding(dp(12),dp(5),dp(12),dp(5));
        return s;
    }

    double lerValor(String valor) {
        String raw = valor.trim()
            .replace("R$","")
            .replace(" ","");

        if(raw.contains(",")) {
            raw = raw.replace(".","").replace(",",".");
        }
        return Double.parseDouble(raw);
    }

    void mensagem(String msg) {
        Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();
    }

    // ==========================================
    // RENDA MENSAL
    // ==========================================

    void editarRendaMensal() {
        LinearLayout layout = criarConteudo();

        layout.addView(texto(
            "Quanto você recebe por mês?",13,cinza
        ));

        EditText valor = campo(
            "Ex.: 2500,00",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(valor);

        double atual = preferencias.getFloat("renda_mensal",0);
        if(atual > 0) valor.setText(String.valueOf(atual));

        criarJanela(
            "Sua renda mensal",
            "Atualize seu salário quando precisar.",
            layout,
            "SALVAR RENDA",
            () -> {
                try {
                    double renda = lerValor(
                        valor.getText().toString()
                    );

                    if(renda < 0) throw new Exception();

                    preferencias.edit()
                        .putFloat("renda_mensal",(float)renda)
                        .apply();

                    atualizar();
                    mensagem("Renda atualizada!");

                } catch(Exception e) {
                    mensagem("Informe um valor válido.");
                }
            }
        );
    }

    // ==========================================
    // ENTRADAS E DESPESAS
    // ==========================================


    // LANÇAMENTO DE DESPESA POR VOZ
    void iniciarLancamentoVoz() {
        try {
            Intent fala = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            fala.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            fala.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");
            fala.putExtra(RecognizerIntent.EXTRA_PROMPT,
                "Diga o valor e onde gastou. Exemplo: gastei 45 reais no mercado.");
            fala.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3);
            startActivityForResult(fala, PEDIDO_VOZ);
        } catch(Exception erro) {
            mensagem("Serviço de reconhecimento de voz indisponível neste aparelho.");
        }
    }

    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        if(pedido != PEDIDO_VOZ) return;
        if(resultado == RESULT_OK && dados != null) {
            ArrayList<String> falas = dados.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS);
            if(falas != null && !falas.isEmpty())
                abrirPreviaLancamentoVoz(falas.get(0));
            else mensagem("Não consegui entender. Tente novamente.");
        }
    }

    double extrairValorFalado(String frase) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
            "(?i)(?:R\\$\\s*)?(\\d{1,3}(?:\\.\\d{3})+(?:,\\d{1,2})?|\\d+(?:[,.]\\d{1,2})?)\\s*(?:reais?|real)?"
        ).matcher(frase);
        if(m.find()) {
            String n = m.group(1);
            if(n.contains(",")) n = n.replace(".","").replace(",",".");
            else if(n.matches("\\d{1,3}(?:\\.\\d{3})+")) n = n.replace(".","");
            return Double.parseDouble(n);
        }
        String t = frase.toLowerCase(new Locale("pt","BR"));
        String[][] numeros = {
            {"um","1"},{"uma","1"},{"dois","2"},{"duas","2"},{"tres","3"},
            {"três","3"},{"quatro","4"},{"cinco","5"},{"seis","6"},
            {"sete","7"},{"oito","8"},{"nove","9"},{"dez","10"},
            {"vinte","20"},{"trinta","30"},{"quarenta","40"},
            {"cinquenta","50"},{"sessenta","60"},{"setenta","70"},
            {"oitenta","80"},{"noventa","90"},{"cem","100"},
            {"cento","100"},{"duzentos","200"},{"trezentos","300"}
        };
        int total=0;
        for(String[] par:numeros) if(t.matches(".*\\b"+par[0]+"\\b.*")) {
            total += Integer.parseInt(par[1]);
            t=t.replaceFirst("\\b"+par[0]+"\\b","");
        }
        return total;
    }

    String categoriaPeloTexto(String frase) {
        String t=frase.toLowerCase(new Locale("pt","BR"));
        if(t.contains("mercado") || t.contains("supermercado") || t.contains("feira")) return "Mercado";
        if(t.contains("água") || t.contains("agua")) return "Água";
        if(t.contains("luz") || t.contains("energia")) return "Luz";
        if(t.contains("delivery") || t.contains("ifood") || t.contains("lanche") || t.contains("restaurante")) return "Delivery";
        if(t.contains("aluguel")) return "Aluguel";
        if(t.contains("internet") || t.contains("wifi")) return "Internet";
        if(t.contains("telefone") || t.contains("celular")) return "Telefone";
        if(t.contains("uber") || t.contains("ônibus") || t.contains("onibus") || t.contains("transporte")) return "Transporte";
        if(t.contains("gasolina") || t.contains("combustível") || t.contains("combustivel") || t.contains("posto")) return "Combustível";
        if(t.contains("farmácia") || t.contains("farmacia") || t.contains("remédio") || t.contains("remedio")) return "Farmácia";
        if(t.contains("cartão") || t.contains("cartao") || t.contains("fatura")) return "Cartão de crédito";
        if(t.contains("assinatura") || t.contains("netflix") || t.contains("spotify")) return "Assinaturas";
        if(t.contains("cinema") || t.contains("passeio") || t.contains("lazer")) return "Lazer";
        return "Outros gastos";
    }

    void abrirPreviaLancamentoVoz(String frase) {
        String catSugerida = categoriaPeloTexto(frase);
        LinearLayout layout = criarConteudo();
        layout.addView(texto("Confira os dados reconhecidos antes de salvar:",13,cinza));
        layout.addView(texto("Você falou: "+frase,11,cinza));

        layout.addView(texto("Descrição",12,cinza));
        EditText descricao = campo("Descrição do gasto",InputType.TYPE_CLASS_TEXT);
        String desc = frase.replaceAll("(?i)\\b(gastei|paguei|comprei|reais?|real|no|na|em|de|r\\$|zero|um|uma|dois|duas|tres|três|quatro|cinco|seis|sete|oito|nove|dez|onze|doze|treze|catorze|quatorze|quinze|dezesseis|dezessete|dezoito|dezenove|vinte|trinta|quarenta|cinquenta|sessenta|setenta|oitenta|noventa|cem|cento|duzentos|trezentos|mil)\\b"," ")
            .replaceAll("[0-9.,]"," ").replaceAll("\\s+"," ").trim();
        descricao.setText(desc.isEmpty() ? "Gasto em "+catSugerida : desc);
        layout.addView(descricao);

        layout.addView(texto("Valor (R$)",12,cinza));
        EditText valor = campo("0,00",
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        double detectado = extrairValorFalado(frase);
        if(detectado>0) valor.setText(String.format(Locale.US,"%.2f",detectado));
        layout.addView(valor);

        layout.addView(texto("Categoria",12,cinza));
        Spinner categoria = criarSpinner(categorias);
        for(int i=0;i<categorias.length;i++)
            if(categorias[i].equals(catSugerida)) { categoria.setSelection(i); break; }
        layout.addView(categoria);

        criarJanela("Lançamento por voz",
            "Revise e confirme. O app só grava após sua autorização.",
            layout,"CONFIRMAR E SALVAR",() -> {
                try {
                    double v=lerValor(valor.getText().toString());
                    String nome=descricao.getText().toString().trim();
                    if(v<=0 || nome.isEmpty()) throw new Exception();
                    banco.salvar(nome,v,0,categoria.getSelectedItem().toString());
                    atualizar();
                    mensagem("Despesa registrada com sucesso!");
                } catch(Exception erro) {
                    mensagem("Confira a descrição e o valor.");
                }
            });
    }

    void adicionar(boolean entrada) {

        LinearLayout layout = criarConteudo();

        layout.addView(texto("Descrição",12,cinza));

        EditText descricao = campo(
            entrada ? "Ex.: Salário" : "Ex.: Compras do mês",
            InputType.TYPE_CLASS_TEXT
        );

        layout.addView(descricao);

        layout.addView(texto("Valor",12,cinza));

        EditText valor = campo(
            "R$ 0,00",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        layout.addView(valor);

        Spinner categoria = null;

        if(!entrada) {
            layout.addView(texto("Categoria do gasto",12,cinza));
            categoria = criarSpinner(categorias);
            layout.addView(categoria);
        }

        final Spinner seletor = categoria;

        criarJanela(
            entrada ? "Adicionar receita":"Adicionar despesa",
            entrada ? "Registre o dinheiro que entrou." :
                "Escolha a categoria e registre seu gasto.",
            layout,
            entrada ? "SALVAR RECEITA":"SALVAR DESPESA",
            () -> {
                try {
                    double v = lerValor(valor.getText().toString());

                    if(v <= 0) throw new Exception();

                    String nome = descricao.getText().toString().trim();

                    if(nome.isEmpty()) {
                        nome = entrada ? "Entrada":"Despesa";
                    }

                    String cat = entrada ? "Entrada":
                        seletor.getSelectedItem().toString();

                    banco.salvar(nome,v,entrada ? 1:0,cat);

                    atualizar();

                    mensagem("Movimentação salva!");

                } catch(Exception e) {
                    mensagem("Confira o valor informado.");
                }
            }
        );
    }

    // ==========================================
    // IMPREVISTOS
    // ==========================================

    void adicionarImprevisto() {

        LinearLayout layout = criarConteudo();

        layout.addView(texto("O que aconteceu?",12,cinza));

        EditText descricao = campo(
            "Descrição do imprevisto",
            InputType.TYPE_CLASS_TEXT
        );

        layout.addView(descricao);

        layout.addView(texto("Valor do imprevisto",12,cinza));

        EditText valor = campo(
            "R$ 0,00",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        layout.addView(valor);

        criarJanela(
            "Novo imprevisto",
            "Esse valor também será incluído nas despesas.",
            layout,
            "REGISTRAR IMPREVISTO",
            () -> {
                try {
                    String nome = descricao.getText().toString().trim();

                    double quantia = lerValor(
                        valor.getText().toString()
                    );

                    if(nome.isEmpty() || quantia <= 0) {
                        throw new Exception();
                    }

                    banco.salvar(nome,quantia,0,"Imprevistos");

                    atualizar();

                    mensagem("Imprevisto registrado!");

                } catch(Exception e) {
                    mensagem("Confira os dados informados.");
                }
            }
        );
    }

    void verImprevistos() {

        LinearLayout lista = criarConteudo();

        Cursor c = banco.getReadableDatabase().rawQuery(
            "SELECT id,descricao,valor,data FROM movimentacoes " +
            "WHERE tipo=0 AND categoria='Imprevistos' " +
            "AND data LIKE ? ORDER BY id DESC",
            new String[]{mesAtual+"%"}
        );

        double total = 0;

        ArrayList<Integer> ids = new ArrayList<>();
        ArrayList<String> nomes = new ArrayList<>();

        while(c.moveToNext()) {

            int id = c.getInt(0);
            String nome = c.getString(1);
            double valor = c.getDouble(2);
            String data = c.getString(3);

            total += valor;

            ids.add(id);
            nomes.add(nome);

            LinearLayout item = criarCard();
            item.setPadding(dp(12),dp(10),dp(12),dp(10));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1,-2);

            p.setMargins(0,dp(5),0,dp(5));
            lista.addView(item,p);

            item.addView(texto(nome,15,branco));
            item.addView(texto(dinheiro(valor),16,vermelho));
            item.addView(texto(data,10,cinza));

            Button excluir = botaoVisual("EXCLUIR IMPREVISTO");
            item.addView(excluir);

            final int idFinal = id;
            final String nomeFinal = nome;

            excluir.setOnClickListener(v ->
                confirmarExclusao(idFinal,nomeFinal)
            );
        }

        c.close();

        if(lista.getChildCount() == 0) {
            lista.addView(texto(
                "Nenhum imprevisto registrado neste mês.",
                14,cinza
            ));
        }

        TextView totalTexto = texto(
            "TOTAL DO MÊS: "+dinheiro(total),18,roxo
        );

        lista.addView(totalTexto,0);

        criarJanela(
            "Histórico de imprevistos",
            "Registros do mês atual.",
            lista,
            null,null
        );
    }

    void confirmarExclusao(int id,String nome) {

        LinearLayout layout = criarConteudo();

        layout.addView(texto(
            "Deseja realmente excluir \""+nome+"\"?",
            14,branco
        ));

        layout.addView(texto(
            "Esta ação não poderá ser desfeita.",
            12,cinza
        ));

        criarJanela(
            "Excluir movimentação?",
            "Confirme antes de continuar.",
            layout,
            "SIM, EXCLUIR",
            () -> {
                banco.excluirMovimentacao(id);
                atualizar();
                mensagem("Movimentação excluída!");
                verImprevistos();
            }
        );
    }

    // ==========================================
    // CONTAS A PAGAR
    // ==========================================

    void cadastrarConta() {

        LinearLayout layout = criarConteudo();

        layout.addView(texto("Nome da conta",12,cinza));

        EditText descricao = campo(
            "Ex.: Conta de luz",
            InputType.TYPE_CLASS_TEXT
        );

        layout.addView(descricao);

        layout.addView(texto("Valor",12,cinza));

        EditText valor = campo(
            "R$ 0,00",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        layout.addView(valor);

        layout.addView(texto("Data de vencimento",12,cinza));

        EditText vencimento = campo(
            "DD/MM/AAAA",
            InputType.TYPE_CLASS_DATETIME
        );

        layout.addView(vencimento);

        layout.addView(texto("Categoria",12,cinza));

        Spinner categoria = criarSpinner(categorias);
        layout.addView(categoria);

        criarJanela(
            "Cadastrar conta",
            "Adicione uma conta para acompanhar o vencimento.",
            layout,
            "SALVAR CONTA",
            () -> {
                try {
                    String nome = descricao.getText().toString().trim();

                    double v = lerValor(valor.getText().toString());

                    String data = vencimento.getText().toString().trim();

                    if(nome.isEmpty() || v <= 0 || data.isEmpty()) {
                        throw new Exception();
                    }

                    banco.salvarConta(
                        nome,v,data,
                        categoria.getSelectedItem().toString()
                    );

                    atualizar();

                    mensagem("Conta cadastrada!");

                } catch(Exception e) {
                    mensagem("Confira os dados informados.");
                }
            }
        );
    }

    void verContas() {

        LinearLayout lista = criarConteudo();

        Cursor c = banco.getReadableDatabase().rawQuery(
            "SELECT id,descricao,valor,vencimento,pago,categoria " +
            "FROM contas ORDER BY pago ASC,id DESC",
            null
        );

        if(c.getCount() == 0) {
            lista.addView(texto(
                "Nenhuma conta cadastrada.",14,cinza
            ));
        }

        while(c.moveToNext()) {

            int id = c.getInt(0);
            String nome = c.getString(1);
            double valor = c.getDouble(2);
            String data = c.getString(3);
            int pago = c.getInt(4);
            String categoria = c.getString(5);

            LinearLayout item = criarCard();
            item.setPadding(dp(12),dp(10),dp(12),dp(10));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1,-2);

            p.setMargins(0,dp(5),0,dp(5));
            lista.addView(item,p);

            item.addView(texto(nome,16,branco));

            item.addView(texto(
                dinheiro(valor),17,pago == 1 ? verde:vermelho
            ));

            item.addView(texto("Categoria: "+categoria,12,cinza));
            item.addView(texto("Vencimento: "+data,12,cinza));

            if(pago == 1) {
                item.addView(texto("✓ CONTA PAGA",12,verde));
            } else {
                Button pagar = botaoVisual("MARCAR COMO PAGA");
                item.addView(pagar);

                pagar.setOnClickListener(v -> {
                    confirmarPagamento(id,nome);
                });
            }
        }

        c.close();

        criarJanela(
            "Contas a pagar",
            "Acompanhe as contas pendentes e pagas.",
            lista,
            "＋ CADASTRAR NOVA CONTA",
            () -> cadastrarConta()
        );
    }

    void confirmarPagamento(int id,String nome) {

        LinearLayout l = criarConteudo();

        l.addView(texto(
            "Confirmar pagamento de "+nome+"?",
            14,branco
        ));

        l.addView(texto(
            "O valor será lançado automaticamente nas despesas.",
            12,cinza
        ));

        criarJanela(
            "Marcar conta como paga",
            "Confirme o pagamento.",
            l,
            "CONFIRMAR PAGAMENTO",
            () -> {
                banco.pagarConta(id);
                atualizar();
                mensagem("Conta marcada como paga!");
                verContas();
            }
        );
    }

    // ==========================================
    // RELATÓRIOS
    // ==========================================

    void abrirRelatorios() {

        LinearLayout l = criarConteudo();

        l.addView(texto("Resumo do mês",16,branco));

        l.addView(texto(
            "Receitas: "+entradasTexto.getText(),14,verde
        ));

        l.addView(texto(
            "Despesas: "+despesasTexto.getText(),14,vermelho
        ));

        l.addView(texto(
            "Saldo: "+saldoTexto.getText(),16,azul
        ));

        l.addView(texto(
            "Imprevistos: "+imprevistosTexto.getText(),14,roxo
        ));

        criarJanela(
            "Relatórios financeiros",
            "Visão geral das movimentações do mês.",
            l,
            null,null
        );
    }

    // ==========================================
    // ATUALIZAÇÃO DOS VALORES
    // ==========================================

    void atualizar() {

        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor c = db.rawQuery(
            "SELECT " +
            "SUM(CASE WHEN tipo=1 THEN valor ELSE 0 END)," +
            "SUM(CASE WHEN tipo=0 THEN valor ELSE 0 END) " +
            "FROM movimentacoes WHERE data LIKE ?",
            new String[]{mesAtual+"%"}
        );

        double entradas = 0, despesas = 0;

        if(c.moveToFirst()) {
            entradas = c.isNull(0) ? 0:c.getDouble(0);
            despesas = c.isNull(1) ? 0:c.getDouble(1);
        }

        c.close();

        totalDespesasTexto.setText(dinheiro(despesas));
        entradasTexto.setText(dinheiro(entradas));
        despesasTexto.setText(dinheiro(despesas));

        double renda = preferencias.getFloat("renda_mensal",0);
        double disponivel = renda - despesas;

        rendaTopoTexto.setText(dinheiro(renda));
        disponivelTopoTexto.setText(dinheiro(disponivel));
        rendaTexto.setText(dinheiro(renda));

        saldoTexto.setText(dinheiro(entradas-despesas));

        Cursor ultima = db.rawQuery(
            "SELECT data FROM movimentacoes " +
            "WHERE tipo=0 AND data LIKE ? " +
            "ORDER BY data DESC LIMIT 1",
            new String[]{mesAtual+"%"}
        );

        if(ultima.moveToFirst() && !ultima.isNull(0)) {

            String dataCompleta = ultima.getString(0);
            String dataFormatada = dataCompleta;

            try {
                Date data = new SimpleDateFormat(
                    "yyyy-MM-dd",Locale.getDefault()
                ).parse(dataCompleta.substring(0,10));

                dataFormatada = new SimpleDateFormat(
                    "dd/MM/yyyy",new Locale("pt","BR")
                ).format(data);

            } catch(Exception erro) { }

            ultimaRetiradaTexto.setText(
                "Última despesa: "+dataFormatada
            );

        } else {
            ultimaRetiradaTexto.setText(
                "Última despesa: nenhuma neste mês"
            );
        }

        ultima.close();

        // Atualiza também os dois valores do cartão de resumo

        View resumo = localizarResumo();

        if(resumo != null && resumo.getTag() instanceof TextView[]) {
            TextView[] t = (TextView[])resumo.getTag();
            t[0].setText(dinheiro(entradas));
            t[1].setText(dinheiro(despesas));
        }

        Cursor imp = db.rawQuery(
            "SELECT SUM(valor) FROM movimentacoes " +
            "WHERE tipo=0 AND categoria='Imprevistos' " +
            "AND data LIKE ?",
            new String[]{mesAtual+"%"}
        );

        double totalImp = 0;

        if(imp.moveToFirst() && !imp.isNull(0)) {
            totalImp = imp.getDouble(0);
        }

        imp.close();

        imprevistosTexto.setText(dinheiro(totalImp));

        Cursor pend = db.rawQuery(
            "SELECT SUM(valor) FROM contas WHERE pago=0",
            null
        );

        double pendentes = 0;

        if(pend.moveToFirst() && !pend.isNull(0)) {
            pendentes = pend.getDouble(0);
        }

        pend.close();

        Cursor pag = db.rawQuery(
            "SELECT SUM(valor) FROM contas " +
            "WHERE pago=1 AND data_pagamento LIKE ?",
            new String[]{mesAtual+"%"}
        );

        double pagas = 0;

        if(pag.moveToFirst() && !pag.isNull(0)) {
            pagas = pag.getDouble(0);
        }

        pag.close();

        pendentesTexto.setText(dinheiro(pendentes));
        pagasTexto.setText(dinheiro(pagas));

        atualizarHistorico();
        atualizarCategorias();

        if(graficoCategorias != null) graficoCategorias.invalidate();
        if(graficoMensal != null) graficoMensal.invalidate();
    }

    View localizarResumo() {
        // Localiza o cartão que contém os textos de receitas e despesas.
        for(int i=0;i<painel.getChildCount();i++) {
            View v = painel.getChildAt(i);

            if(v instanceof LinearLayout) {
                Object tag = v.getTag();

                if(tag instanceof TextView[]) return v;
            }
        }

        return null;
    }

    // ==========================================
    // ÚLTIMAS MOVIMENTAÇÕES
    // ==========================================

    void atualizarHistorico() {

        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor h = db.rawQuery(
            "SELECT id,descricao,valor,tipo,categoria " +
            "FROM movimentacoes ORDER BY id DESC LIMIT 10",
            null
        );

        historicoLista.removeAllViews();

        if(h.getCount() == 0) {

            LinearLayout vazio = criarCard();
            vazio.setPadding(dp(12),dp(12),dp(12),dp(12));

            vazio.addView(texto(
                "Nenhuma movimentação registrada.",14,cinza
            ));

            historicoLista.addView(vazio);
        }

        while(h.moveToNext()) {

            int id = h.getInt(0);
            String nome = h.getString(1);
            double valor = h.getDouble(2);
            int tipo = h.getInt(3);
            String categoria = h.getString(4);

            LinearLayout item = criarCard();
            item.setPadding(dp(12),dp(8),dp(12),dp(8));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1,-2);

            p.setMargins(0,dp(4),0,dp(4));
            historicoLista.addView(item,p);

            LinearLayout linha = new LinearLayout(this);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setOrientation(LinearLayout.HORIZONTAL);

            item.addView(linha);

            TextView sinal = texto(
                tipo == 1 ? "＋":"－",
                19,tipo == 1 ? verde:vermelho
            );
            sinal.setGravity(Gravity.CENTER);
            sinal.setBackground(forma(
                tipo == 1 ? Color.rgb(232,239,232):
                    Color.rgb(247,239,236),18
            ));
            LinearLayout.LayoutParams sinalP =
                new LinearLayout.LayoutParams(dp(36),dp(36));
            linha.addView(sinal,sinalP);

            TextView nomeTexto = texto(nome,14,branco);

            LinearLayout.LayoutParams np =
                new LinearLayout.LayoutParams(0,-2,1);

            np.setMargins(dp(8),0,dp(5),0);
            linha.addView(nomeTexto,np);

            linha.addView(texto(
                dinheiro(valor),13,tipo == 1 ? verde:vermelho
            ));

            item.addView(texto(
                categoria == null ? "":categoria,11,cinza
            ));

            Button excluir = botaoVisual("Excluir");
            excluir.setTextSize(10);
            excluir.setTextColor(vermelho);
            excluir.setMinHeight(dp(34));
            excluir.setPadding(dp(10),0,dp(10),0);
            excluir.setBackground(forma(Color.rgb(247,239,236),12));
            LinearLayout.LayoutParams excluirP =
                new LinearLayout.LayoutParams(-2,dp(36));
            excluirP.gravity = Gravity.RIGHT;
            item.addView(excluir,excluirP);

            excluir.setOnClickListener(v ->
                confirmarExclusaoGeral(id,nome)
            );
        }

        h.close();
    }

    void confirmarExclusaoGeral(int id,String nome) {

        LinearLayout l = criarConteudo();

        l.addView(texto(
            "Deseja excluir \""+nome+"\" permanentemente?",
            14,branco
        ));

        l.addView(texto(
            "Esta ação não poderá ser desfeita.",
            12,cinza
        ));

        criarJanela(
            "Excluir movimentação?",
            "Confirme a exclusão.",
            l,
            "SIM, EXCLUIR",
            () -> {
                banco.excluirMovimentacao(id);
                atualizar();
                mensagem("Movimentação excluída!");
            }
        );
    }

    // ==========================================
    // GRÁFICO DE CATEGORIAS
    // ==========================================

    class GraficoCategorias extends View {

        Paint tinta = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int[] cores = {
            Color.rgb(111,139,119),
            Color.rgb(190,137,130),
            Color.rgb(133,157,169),
            Color.rgb(157,143,166),
            Color.rgb(194,169,130),
            Color.rgb(155,160,146)
        };

        GraficoCategorias() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            ArrayList<String> nomes = new ArrayList<>();
            ArrayList<Double> valores = new ArrayList<>();

            Cursor c = banco.getReadableDatabase().rawQuery(
                "SELECT categoria,SUM(valor) FROM movimentacoes " +
                "WHERE tipo=0 AND data LIKE ? " +
                "GROUP BY categoria ORDER BY SUM(valor) DESC",
                new String[]{mesAtual+"%"}
            );

            double total = 0;
            double outros = 0;
            int indice = 0;

            while(c.moveToNext()) {
                double valor = c.getDouble(1);
                total += valor;
                String nome = c.isNull(0) ?
                    "Outros gastos" : c.getString(0);

                if(indice < 5) {
                    nomes.add(nome);
                    valores.add(valor);
                } else {
                    outros += valor;
                }
                indice++;
            }
            c.close();

            if(outros > 0) {
                nomes.add("Outras categorias");
                valores.add(outros);
            }

            float largura = getWidth();
            float altura = getHeight();

            if(total <= 0 || nomes.size() == 0) {
                tinta.setColor(cinza);
                tinta.setTextSize(dp(13));
                tinta.setTextAlign(Paint.Align.CENTER);
                canvas.drawText(
                    "Adicione despesas para visualizar a distribuição",
                    largura/2,altura/2,tinta
                );
                tinta.setTextAlign(Paint.Align.LEFT);
                return;
            }

            float raio = Math.min(dp(78),
                Math.min(largura*0.235f,altura*0.36f));
            float centroX = largura*0.265f;
            float centroY = altura*0.50f;
            RectF pizza = new RectF(
                centroX-raio,centroY-raio,
                centroX+raio,centroY+raio
            );

            float inicio = -90;
            for(int i=0;i<valores.size();i++) {
                float angulo = (float)(valores.get(i)/total*360.0);
                tinta.setColor(cores[i % cores.length]);
                tinta.setStyle(Paint.Style.FILL);
                canvas.drawArc(pizza,inicio,angulo,true,tinta);
                if(angulo >= 18) {
                    String pct = String.format(Locale.getDefault(),"%.0f%%",
                        valores.get(i)/total*100.0);
                    double meio = Math.toRadians(inicio+angulo/2.0);
                    float rTexto = raio*0.64f;
                    float px = centroX+(float)Math.cos(meio)*rTexto;
                    float py = centroY+(float)Math.sin(meio)*rTexto;
                    tinta.setColor(Color.WHITE);
                    tinta.setTextSize(dp(11));
                    tinta.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
                    tinta.setTextAlign(Paint.Align.CENTER);
                    canvas.drawText(pct,px,py+dp(4),tinta);
                    tinta.setTextAlign(Paint.Align.LEFT);
                    tinta.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
                }
                inicio += angulo;
            }

            float legendaX = largura*0.535f;
            float maxTexto = largura-legendaX-dp(5);
            float linhaAltura = Math.min(dp(37),
                (altura-dp(16))/nomes.size());
            float y = Math.max(dp(18),
                (altura-linhaAltura*nomes.size())/2f);

            for(int i=0;i<nomes.size();i++) {
                float linhaY = y+i*linhaAltura;

                tinta.setColor(cores[i % cores.length]);
                canvas.drawRoundRect(
                    legendaX,linhaY+dp(2),
                    legendaX+dp(9),linhaY+dp(11),
                    dp(3),dp(3),tinta
                );

                double percentual = valores.get(i)/total*100.0;
                String percentualTexto = String.format(
                    Locale.getDefault(),"%.1f%%",percentual
                );

                tinta.setColor(branco);
                tinta.setTextSize(dp(10));
                tinta.setTypeface(Typeface.create(
                    "sans-serif-medium",Typeface.NORMAL
                ));

                String nome = nomes.get(i);
                while(nome.length()>3 &&
                    tinta.measureText(nome)>maxTexto-dp(42)) {
                    nome = nome.substring(0,nome.length()-1);
                }
                if(!nome.equals(nomes.get(i))) nome += "…";

                canvas.drawText(
                    nome,legendaX+dp(14),linhaY+dp(10),tinta
                );

                tinta.setTextAlign(Paint.Align.RIGHT);
                tinta.setColor(verde);
                canvas.drawText(
                    percentualTexto,largura-dp(4),
                    linhaY+dp(10),tinta
                );
                tinta.setTextAlign(Paint.Align.LEFT);

                tinta.setTypeface(Typeface.create(
                    "sans-serif",Typeface.NORMAL
                ));
                tinta.setColor(cinza);
                tinta.setTextSize(dp(9));
                canvas.drawText(
                    dinheiro(valores.get(i)),
                    legendaX+dp(14),linhaY+dp(24),tinta
                );
            }
        }
    }

    class GraficoMensal extends View {

        Paint tinta = new Paint(Paint.ANTI_ALIAS_FLAG);

        GraficoMensal() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            SQLiteDatabase db = banco.getReadableDatabase();

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.DAY_OF_MONTH,1);

            ArrayList<String> meses = new ArrayList<>();
            ArrayList<Double> receitas = new ArrayList<>();
            ArrayList<Double> despesas = new ArrayList<>();

            SimpleDateFormat formatoMes =
                new SimpleDateFormat("yyyy-MM",Locale.getDefault());

            SimpleDateFormat nomeMes =
                new SimpleDateFormat("MMM",new Locale("pt","BR"));

            for(int i=5;i>=0;i--) {

                Calendar item = (Calendar)cal.clone();
                item.add(Calendar.MONTH,-i);

                String chave = formatoMes.format(item.getTime());
                meses.add(nomeMes.format(item.getTime()));

                Cursor c = db.rawQuery(
                    "SELECT " +
                    "SUM(CASE WHEN tipo=1 THEN valor ELSE 0 END)," +
                    "SUM(CASE WHEN tipo=0 THEN valor ELSE 0 END) " +
                    "FROM movimentacoes WHERE data LIKE ?",
                    new String[]{chave+"%"}
                );

                double r=0,d=0;

                if(c.moveToFirst()) {
                    r = c.isNull(0)?0:c.getDouble(0);
                    d = c.isNull(1)?0:c.getDouble(1);
                }

                c.close();

                receitas.add(r);
                despesas.add(d);
            }

            float largura = getWidth();
            float altura = getHeight();

            double maior = 1;

            for(int i=0;i<6;i++) {
                maior = Math.max(maior,receitas.get(i));
                maior = Math.max(maior,despesas.get(i));
            }

            tinta.setColor(verde);
            tinta.setTextSize(dp(11));
            canvas.drawText("■ Receitas",dp(5),dp(14),tinta);

            tinta.setColor(vermelho);
            canvas.drawText("■ Despesas",dp(105),dp(14),tinta);

            float base = altura-dp(30);
            float topo = dp(30);
            float alturaGrafico = base-topo;
            float grupo = largura/6f;
            float barra = dp(10);

            for(int i=0;i<6;i++) {

                float centro = grupo*i+grupo/2;

                float hReceita =
                    (float)(receitas.get(i)/maior)*alturaGrafico;

                float hDespesa =
                    (float)(despesas.get(i)/maior)*alturaGrafico;

                tinta.setColor(verde);

                canvas.drawRoundRect(
                    centro-barra-dp(2),base-hReceita,
                    centro-dp(2),base,dp(3),dp(3),tinta
                );

                tinta.setColor(vermelho);

                canvas.drawRoundRect(
                    centro+dp(2),base-hDespesa,
                    centro+barra+dp(2),base,dp(3),dp(3),tinta
                );

                tinta.setColor(cinza);
                tinta.setTextSize(dp(10));

                String nome = meses.get(i);
                float medida = tinta.measureText(nome);

                canvas.drawText(
                    nome,centro-medida/2,altura-dp(8),tinta
                );
            }
        }
    }

    // ==========================================
    // BANCO DE DADOS - MANTIDO NA VERSÃO 3
    // ==========================================

    class Banco extends SQLiteOpenHelper {

        Banco() {
            super(
                MainActivity.this,
                "financeiro_drew.db",
                null,
                3
            );
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(
                "CREATE TABLE movimentacoes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "descricao TEXT," +
                "valor REAL," +
                "tipo INTEGER," +
                "data TEXT," +
                "categoria TEXT)"
            );

            criarTabelaContas(db);
        }

        void criarTabelaContas(SQLiteDatabase db) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS contas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "descricao TEXT," +
                "valor REAL," +
                "vencimento TEXT," +
                "pago INTEGER DEFAULT 0," +
                "categoria TEXT," +
                "data_pagamento TEXT)"
            );
        }

        @Override
        public void onUpgrade(
            SQLiteDatabase db,int antiga,int nova
        ) {
            if(antiga < 2) {
                db.execSQL(
                    "ALTER TABLE movimentacoes ADD COLUMN categoria TEXT " +
                    "DEFAULT 'Outros gastos'"
                );

                criarTabelaContas(db);
            }

            if(antiga < 3) {
                db.execSQL(
                    "ALTER TABLE contas ADD COLUMN data_pagamento TEXT"
                );
            }
        }

        void salvar(
            String descricao,double valor,int tipo,String categoria
        ) {
            ContentValues dados = new ContentValues();

            dados.put("descricao",descricao);
            dados.put("valor",valor);
            dados.put("tipo",tipo);
            dados.put("categoria",categoria);
            dados.put("data",dataHoje());

            getWritableDatabase().insert(
                "movimentacoes",null,dados
            );
        }

        void excluirMovimentacao(int id) {
            getWritableDatabase().delete(
                "movimentacoes",
                "id=?",
                new String[]{String.valueOf(id)}
            );
        }

        void salvarConta(
            String descricao,double valor,
            String vencimento,String categoria
        ) {
            ContentValues dados = new ContentValues();

            dados.put("descricao",descricao);
            dados.put("valor",valor);
            dados.put("vencimento",vencimento);
            dados.put("pago",0);
            dados.put("categoria",categoria);

            getWritableDatabase().insert(
                "contas",null,dados
            );
        }

        void pagarConta(int id) {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();

            try {
                Cursor c = db.rawQuery(
                    "SELECT descricao,valor,categoria " +
                    "FROM contas WHERE id=? AND pago=0",
                    new String[]{String.valueOf(id)}
                );

                if(c.moveToFirst()) {
                    String descricao = c.getString(0);
                    double valor = c.getDouble(1);
                    String categoria = c.getString(2);

                    ContentValues movimento = new ContentValues();

                    movimento.put("descricao",descricao);
                    movimento.put("valor",valor);
                    movimento.put("tipo",0);
                    movimento.put("categoria",categoria);
                    movimento.put("data",dataHoje());

                    db.insert(
                        "movimentacoes",null,movimento
                    );

                    ContentValues conta = new ContentValues();

                    conta.put("pago",1);
                    conta.put("data_pagamento",dataHoje());

                    db.update(
                        "contas",
                        conta,
                        "id=? AND pago=0",
                        new String[]{String.valueOf(id)}
                    );
                }

                c.close();
                db.setTransactionSuccessful();

            } finally {
                db.endTransaction();
            }
        }
    }
}