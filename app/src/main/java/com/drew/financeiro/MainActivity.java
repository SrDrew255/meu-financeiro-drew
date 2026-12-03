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
    LinearLayout criarCard() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(forma(card, 17));
        c.setElevation(dp(3));
        return c;
    }

    TextView texto(String valor, int tamanho, int cor) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(dp(4), dp(5), dp(4), dp(5));
        return t;
    }

    void espaco(int altura) {
        View v = new View(this);
        v.setLayoutParams(
            new LinearLayout.LayoutParams(1, dp(altura))
        );
        painel.addView(v);
    }

    void botao(
        String nome,
        int corFundo,
        int corTexto,
        Runnable acao
    ) {
        Button b = new Button(this);
        b.setText(nome);
        b.setTextColor(corTexto);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(forma(corFundo, 14));
        b.setMinHeight(dp(52));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(5), 0, dp(5));

        painel.addView(b, p);
        b.setOnClickListener(v -> acao.run());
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
        return s;
    }

    EditText campo(String dica, int tipo) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setTextColor(branco);
        e.setHintTextColor(cinza);
        e.setInputType(tipo);
        return e;
    }

    double lerValor(String valor) {
        String raw = valor.trim()
            .replace("R$", "")
            .replace(" ", "");

        if (raw.contains(",")) {
            raw = raw.replace(".", "")
                     .replace(",", ".");
        }

        return Double.parseDouble(raw);
    }

    void editarRendaMensal() {
        EditText valor = campo(
            "Quanto você recebe por mês?",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        double atual = preferencias.getFloat(
            "renda_mensal", 0
        );

        if (atual > 0) {
            valor.setText(String.valueOf(atual));
        }

        new AlertDialog.Builder(this)
            .setTitle("Editar renda mensal")
            .setMessage(
                "Esse valor será apenas informativo. " +
                "Não será lançado novamente como entrada."
            )
            .setView(valor)
            .setPositiveButton("SALVAR", (d, w) -> {
                try {
                    double renda = lerValor(
                        valor.getText().toString()
                    );

                    if (renda < 0) {
                        throw new Exception();
                    }

                    preferencias.edit()
                        .putFloat(
                            "renda_mensal",
                            (float) renda
                        )
                        .apply();

                    atualizar();

                    Toast.makeText(
                        this,
                        "Renda mensal atualizada!",
                        Toast.LENGTH_SHORT
                    ).show();

                } catch (Exception e) {
                    Toast.makeText(
                        this,
                        "Informe um valor válido.",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            })
            .setNegativeButton("CANCELAR", null)
            .show();
    }

    void adicionar(boolean entrada) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10), dp(5), dp(10), dp(5));

        EditText descricao = campo(
            "Descrição",
            InputType.TYPE_CLASS_TEXT
        );
        layout.addView(descricao);

        EditText valor = campo(
            "Valor em reais",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(valor);

        Spinner categoria = null;

        if (!entrada) {
            layout.addView(texto(
                "Escolha onde foi o gasto",
                13,
                cinza
            ));

            categoria = criarSpinner(categorias);
            layout.addView(categoria);
        }

        final Spinner seletor = categoria;

        new AlertDialog.Builder(this)
            .setTitle(
                entrada ? "Nova entrada" : "Nova despesa"
            )
            .setView(layout)
            .setPositiveButton("SALVAR", (d, w) -> {
                try {
                    double v = lerValor(
                        valor.getText().toString()
                    );

                    if (v <= 0) {
                        throw new Exception();
                    }

                    String nome = descricao.getText()
                        .toString().trim();

                    if (nome.isEmpty()) {
                        nome = entrada
                            ? "Entrada"
                            : "Despesa";
                    }

                    String cat = entrada
                        ? "Entrada"
                        : seletor.getSelectedItem().toString();

                    banco.salvar(
                        nome,
                        v,
                        entrada ? 1 : 0,
                        cat
                    );

                    atualizar();

                    Toast.makeText(
                        this,
                        "Movimentação salva!",
                        Toast.LENGTH_SHORT
                    ).show();

                } catch (Exception e) {
                    Toast.makeText(
                        this,
                        "Confira o valor informado.",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            })
            .setNegativeButton("CANCELAR", null)
            .show();
    }

    void cadastrarConta() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10), dp(5), dp(10), dp(5));

        EditText descricao = campo(
            "Nome da conta",
            InputType.TYPE_CLASS_TEXT
        );
        layout.addView(descricao);

        EditText valor = campo(
            "Valor em reais",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(valor);

        EditText vencimento = campo(
            "Vencimento (DD/MM/AAAA)",
            InputType.TYPE_CLASS_DATETIME
        );
        layout.addView(vencimento);

        layout.addView(texto(
            "Categoria da conta",
            13,
            cinza
        ));

        Spinner categoria = criarSpinner(categorias);
        layout.addView(categoria);

        new AlertDialog.Builder(this)
            .setTitle("Cadastrar conta")
            .setView(layout)
            .setPositiveButton("SALVAR", (d, w) -> {
                try {
                    String nome = descricao.getText()
                        .toString().trim();

                    double v = lerValor(
                        valor.getText().toString()
                    );

                    String data = vencimento.getText()
                        .toString().trim();

                    if (nome.isEmpty() ||
                        v <= 0 ||
                        data.isEmpty()) {
                        throw new Exception();
                    }

                    banco.salvarConta(
                        nome,
                        v,
                        data,
                        categoria.getSelectedItem().toString()
                    );

                    atualizar();

                    Toast.makeText(
                        this,
                        "Conta cadastrada!",
                        Toast.LENGTH_SHORT
                    ).show();

                } catch (Exception e) {
                    Toast.makeText(
                        this,
                        "Confira os dados informados.",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            })
            .setNegativeButton("CANCELAR", null)
            .show();
    }

    void verContas() {
        ScrollView scroll = new ScrollView(this);

        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding(
            dp(12), dp(8), dp(12), dp(8)
        );

        scroll.addView(lista);

        Cursor c = banco.getReadableDatabase().rawQuery(
            "SELECT id, descricao, valor, vencimento, " +
            "pago, categoria FROM contas " +
            "ORDER BY pago ASC, id DESC",
            null
        );

        if (c.getCount() == 0) {
            lista.addView(texto(
                "Nenhuma conta cadastrada.",
                14,
                cinza
            ));
        }

        while (c.moveToNext()) {
            int id = c.getInt(0);
            String nome = c.getString(1);
            double valor = c.getDouble(2);
            String data = c.getString(3);
            int pago = c.getInt(4);
            String categoria = c.getString(5);

            LinearLayout item = criarCard();
            item.setPadding(
                dp(12), dp(10), dp(12), dp(10)
            );

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

            p.setMargins(0, dp(5), 0, dp(5));
            lista.addView(item, p);

            item.addView(texto(nome, 15, branco));
            item.addView(texto(
                dinheiro(valor),
                14,
                pago == 1 ? verde : vermelho
            ));

            item.addView(texto(
                "Categoria: " + categoria,
                12,
                cinza
            ));

            item.addView(texto(
                "Vencimento: " + data,
                12,
                cinza
            ));

            if (pago == 1) {
                item.addView(texto(
                    "PAGA",
                    12,
                    verde
                ));
            } else {
                Button pagar = new Button(this);
                pagar.setText("MARCAR COMO PAGA");
                pagar.setTextSize(11);
                pagar.setAllCaps(false);
                item.addView(pagar);

                pagar.setOnClickListener(v -> {
                    banco.pagarConta(id);

                    atualizar();

                    Toast.makeText(
                        this,
                        "Conta marcada como paga!",
                        Toast.LENGTH_SHORT
                    ).show();

                    verContas();
                });
            }
        }

        c.close();

        AlertDialog dialog =
            new AlertDialog.Builder(this)
                .setTitle("CONTAS A PAGAR")
                .setView(scroll)
                .setPositiveButton("FECHAR", null)
                .setNeutralButton(
                    "＋ NOVA CONTA",
                    null
                )
                .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(
                AlertDialog.BUTTON_NEUTRAL
            ).setOnClickListener(x -> {
                dialog.dismiss();
                cadastrarConta();
            });
        });

        dialog.show();
    }

    void atualizar() {
        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor c = db.rawQuery(
            "SELECT " +
            "SUM(CASE WHEN tipo=1 THEN valor ELSE 0 END), " +
            "SUM(CASE WHEN tipo=0 THEN valor ELSE 0 END) " +
            "FROM movimentacoes WHERE data LIKE ?",
            new String[]{mesAtual + "%"}
        );

        double entradas = 0;
        double despesas = 0;

        if (c.moveToFirst()) {
            entradas = c.isNull(0) ? 0 : c.getDouble(0);
            despesas = c.isNull(1) ? 0 : c.getDouble(1);
        }

        c.close();

        totalDespesasTexto.setText(dinheiro(despesas));
        entradasTexto.setText(dinheiro(entradas));
        despesasTexto.setText(dinheiro(despesas));
        saldoTexto.setText(dinheiro(entradas - despesas));

        double renda = preferencias.getFloat(
            "renda_mensal", 0
        );

        rendaTexto.setText(dinheiro(renda));

        Cursor pend = db.rawQuery(
            "SELECT SUM(valor) FROM contas WHERE pago=0",
            null
        );

        double pendentes = 0;

        if (pend.moveToFirst() && !pend.isNull(0)) {
            pendentes = pend.getDouble(0);
        }

        pend.close();

        Cursor pag = db.rawQuery(
            "SELECT SUM(valor) FROM contas " +
            "WHERE pago=1 AND data_pagamento LIKE ?",
            new String[]{mesAtual + "%"}
        );

        double pagas = 0;

        if (pag.moveToFirst() && !pag.isNull(0)) {
            pagas = pag.getDouble(0);
        }

        pag.close();

        pendentesTexto.setText(dinheiro(pendentes));
        pagasTexto.setText(dinheiro(pagas));

        atualizarHistorico();

        if (graficoCategorias != null) {
            graficoCategorias.invalidate();
        }

        if (graficoMensal != null) {
            graficoMensal.invalidate();
        }
    }

    void atualizarHistorico() {
        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor h = db.rawQuery(
            "SELECT descricao, valor, tipo, categoria " +
            "FROM movimentacoes " +
            "ORDER BY id DESC LIMIT 10",
            null
        );

        historicoLista.removeAllViews();

        if (h.getCount() == 0) {
            LinearLayout vazio = criarCard();
            vazio.setPadding(
                dp(12), dp(12), dp(12), dp(12)
            );

            vazio.addView(texto(
                "Nenhuma movimentação registrada.",
                14,
                cinza
            ));

            historicoLista.addView(vazio);
        }

        while (h.moveToNext()) {
            String nome = h.getString(0);
            double valor = h.getDouble(1);
            int tipo = h.getInt(2);
            String categoria = h.getString(3);

            LinearLayout item = criarCard();
            item.setPadding(
                dp(12), dp(8), dp(12), dp(8)
            );

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

            p.setMargins(0, dp(4), 0, dp(4));
            historicoLista.addView(item, p);

            LinearLayout linha = new LinearLayout(this);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            item.addView(linha);

            linha.addView(texto(
                tipo == 1 ? "＋" : "－",
                22,
                tipo == 1 ? verde : vermelho
            ));

            TextView nomeTexto = texto(
                nome,
                14,
                branco
            );

            LinearLayout.LayoutParams np =
                new LinearLayout.LayoutParams(0, -2, 1);

            np.setMargins(dp(8), 0, dp(5), 0);
            linha.addView(nomeTexto, np);

            linha.addView(texto(
                dinheiro(valor),
                13,
                tipo == 1 ? verde : vermelho
            ));

            item.addView(texto(
                categoria == null ? "" : categoria,
                11,
                cinza
            ));
        }

        h.close();
    }