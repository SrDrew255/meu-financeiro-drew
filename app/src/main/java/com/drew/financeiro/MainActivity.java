package com.drew.financeiro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.text.InputType;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends Activity {

    int fundo = Color.rgb(12, 17, 24);
    int card = Color.rgb(25, 35, 42);
    int verde = Color.rgb(0, 210, 125);
    int vermelho = Color.rgb(240, 90, 100);
    int branco = Color.WHITE;
    int cinza = Color.rgb(155, 170, 180);
    int azul = Color.rgb(65, 145, 255);

    LinearLayout painel;
    LinearLayout historicoLista;

    TextView totalDespesasTexto;
    TextView entradasTexto;
    TextView despesasTexto;
    TextView saldoTexto;
    TextView pendentesTexto;
    TextView pagasTexto;
    TextView rendaTexto;

    GraficoCategorias graficoCategorias;
    GraficoMensal graficoMensal;

    Banco banco;
    SharedPreferences preferencias;

    String mesAtual;
    String mesNome;

    String[] categorias = {
        "Cartão de crédito",
        "Mercado",
        "Água",
        "Luz",
        "Delivery",
        "Aluguel",
        "Internet",
        "Telefone",
        "Transporte",
        "Combustível",
        "Farmácia",
        "Assinaturas",
        "Lazer",
        "Gastos fixos mensais",
        "Outros gastos"
    };

    String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(
            new Locale("pt", "BR")
        ).format(valor);
    }

    int dp(int valor) {
        return (int) (valor * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable forma(int cor, int raio) {
        GradientDrawable f = new GradientDrawable();
        f.setColor(cor);
        f.setCornerRadius(dp(raio));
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

        getWindow().setStatusBarColor(fundo);
        getWindow().setNavigationBarColor(fundo);

        preferencias = getSharedPreferences(
            "financeiro_config",
            MODE_PRIVATE
        );

        Calendar calendario = Calendar.getInstance();

        mesAtual = new SimpleDateFormat(
            "yyyy-MM",
            Locale.getDefault()
        ).format(calendario.getTime());

        mesNome = new SimpleDateFormat(
            "MMMM yyyy",
            new Locale("pt", "BR")
        ).format(calendario.getTime());

        banco = new Banco();

        montarTela();
        atualizar();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (banco != null && saldoTexto != null) {
            atualizar();
        }
    }

    void montarTela() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(fundo);

        painel = new LinearLayout(this);
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(
            dp(18), dp(22), dp(18), dp(30)
        );

        scroll.addView(painel);
        setContentView(scroll);

        TextView titulo = texto(
            "Meu Financeiro",
            26,
            branco
        );
        titulo.setGravity(Gravity.CENTER);
        painel.addView(titulo);

        TextView subtitulo = texto(
            "DREW • Painel financeiro",
            13,
            cinza
        );
        subtitulo.setGravity(Gravity.CENTER);
        painel.addView(subtitulo);

        TextView mes = texto(
            mesNome.toUpperCase(new Locale("pt", "BR")),
            11,
            azul
        );
        mes.setGravity(Gravity.CENTER);
        painel.addView(mes);

        espaco(18);

        LinearLayout principal = criarCard();
        principal.setPadding(
            dp(18), dp(18), dp(18), dp(18)
        );
        painel.addView(principal);

        principal.addView(texto(
            "TOTAL DE DESPESAS NO MÊS",
            13,
            vermelho
        ));

        totalDespesasTexto = texto(
            "R$ 0,00",
            30,
            branco
        );
        principal.addView(totalDespesasTexto);

        principal.addView(texto(
            "Despesas registradas neste mês",
            12,
            cinza
        ));

        espaco(12);

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(linha);

        LinearLayout receitaCard = criarCard();
        receitaCard.setPadding(
            dp(12), dp(12), dp(12), dp(12)
        );

        LinearLayout.LayoutParams p1 =
            new LinearLayout.LayoutParams(0, -2, 1);
        p1.setMargins(0, 0, dp(6), 0);
        linha.addView(receitaCard, p1);

        receitaCard.addView(texto(
            "↑ RECEITAS",
            12,
            verde
        ));

        entradasTexto = texto(
            "R$ 0,00",
            17,
            branco
        );
        receitaCard.addView(entradasTexto);

        LinearLayout despesaCard = criarCard();
        despesaCard.setPadding(
            dp(12), dp(12), dp(12), dp(12)
        );

        LinearLayout.LayoutParams p2 =
            new LinearLayout.LayoutParams(0, -2, 1);
        p2.setMargins(dp(6), 0, 0, 0);
        linha.addView(despesaCard, p2);

        despesaCard.addView(texto(
            "↓ DESPESAS",
            12,
            vermelho
        ));

        despesasTexto = texto(
            "R$ 0,00",
            17,
            branco
        );
        despesaCard.addView(despesasTexto);

        espaco(10);

        LinearLayout saldoCard = criarCard();
        saldoCard.setPadding(
            dp(14), dp(12), dp(14), dp(12)
        );
        painel.addView(saldoCard);

        saldoCard.addView(texto(
            "SALDO DO MÊS",
            12,
            azul
        ));

        saldoTexto = texto(
            "R$ 0,00",
            21,
            branco
        );
        saldoCard.addView(saldoTexto);

        espaco(10);

        LinearLayout rendaCard = criarCard();
        rendaCard.setPadding(
            dp(14), dp(12), dp(14), dp(12)
        );
        painel.addView(rendaCard);

        rendaCard.addView(texto(
            "RENDA MENSAL CADASTRADA",
            12,
            verde
        ));

        rendaTexto = texto(
            "R$ 0,00",
            19,
            branco
        );
        rendaCard.addView(rendaTexto);

        Button editarRenda = new Button(this);
        editarRenda.setText("EDITAR RENDA MENSAL");
        editarRenda.setAllCaps(false);
        editarRenda.setTextSize(12);
        rendaCard.addView(editarRenda);
        editarRenda.setOnClickListener(
            v -> editarRendaMensal()
        );

        espaco(18);

        painel.addView(texto(
            "GASTOS POR CATEGORIA",
            18,
            branco
        ));

        painel.addView(texto(
            "Distribuição das despesas deste mês",
            12,
            cinza
        ));

        graficoCategorias = new GraficoCategorias();
        graficoCategorias.setLayoutParams(
            new LinearLayout.LayoutParams(-1, dp(245))
        );
        painel.addView(graficoCategorias);

        espaco(18);

        painel.addView(texto(
            "EVOLUÇÃO FINANCEIRA",
            18,
            branco
        ));

        painel.addView(texto(
            "Comparação de receitas e despesas",
            12,
            cinza
        ));

        graficoMensal = new GraficoMensal();
        graficoMensal.setLayoutParams(
            new LinearLayout.LayoutParams(-1, dp(220))
        );
        painel.addView(graficoMensal);

        espaco(18);

        painel.addView(texto(
            "CONTAS A PAGAR",
            18,
            branco
        ));

        LinearLayout contasLinha = new LinearLayout(this);
        contasLinha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(contasLinha);

        LinearLayout pendenteCard = criarCard();
        pendenteCard.setPadding(
            dp(12), dp(12), dp(12), dp(12)
        );

        LinearLayout.LayoutParams cp1 =
            new LinearLayout.LayoutParams(0, -2, 1);
        cp1.setMargins(0, 0, dp(6), 0);
        contasLinha.addView(pendenteCard, cp1);

        pendenteCard.addView(texto(
            "PENDENTES",
            11,
            azul
        ));

        pendentesTexto = texto(
            "R$ 0,00",
            16,
            branco
        );
        pendenteCard.addView(pendentesTexto);

        LinearLayout pagaCard = criarCard();
        pagaCard.setPadding(
            dp(12), dp(12), dp(12), dp(12)
        );

        LinearLayout.LayoutParams cp2 =
            new LinearLayout.LayoutParams(0, -2, 1);
        cp2.setMargins(dp(6), 0, 0, 0);
        contasLinha.addView(pagaCard, cp2);

        pagaCard.addView(texto(
            "PAGAS",
            11,
            verde
        ));

        pagasTexto = texto(
            "R$ 0,00",
            16,
            branco
        );
        pagaCard.addView(pagasTexto);

        espaco(18);

        painel.addView(texto(
            "MOVIMENTAÇÕES",
            18,
            branco
        ));

        botao(
            "＋ ADICIONAR ENTRADA",
            verde,
            fundo,
            () -> adicionar(true)
        );

        botao(
            "－ ADICIONAR DESPESA",
            card,
            branco,
            () -> adicionar(false)
        );

        botao(
            "CONTAS A PAGAR",
            card,
            azul,
            () -> verContas()
        );

        botao(
            "＋ CADASTRAR CONTA",
            card,
            branco,
            () -> cadastrarConta()
        );

        espaco(18);

        painel.addView(texto(
            "ÚLTIMAS MOVIMENTAÇÕES",
            18,
            branco
        ));

        historicoLista = new LinearLayout(this);
        historicoLista.setOrientation(
            LinearLayout.VERTICAL
        );
        painel.addView(historicoLista);
    }