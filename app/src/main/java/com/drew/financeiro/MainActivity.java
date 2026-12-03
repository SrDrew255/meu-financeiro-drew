
package com.drew.financeiro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.content.res.ColorStateList;
import android.text.InputType;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    int fundo = Color.rgb(12, 17, 24);
    int card = Color.rgb(25, 35, 42);
    int verde = Color.rgb(0, 210, 125);
    int vermelho = Color.rgb(240, 90, 100);
    int branco = Color.WHITE;
    int cinza = Color.rgb(155, 170, 180);

    LinearLayout painel;
    LinearLayout historicoLista;
    TextView saldoTexto, entradasTexto, despesasTexto;

    Banco banco;

    String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(
            new Locale("pt", "BR")
        ).format(valor);
    }

    int dp(int valor) {
        return (int) (valor * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable fundoArredondado(int cor, int raio) {
        GradientDrawable forma = new GradientDrawable();
        forma.setColor(cor);
        forma.setCornerRadius(dp(raio));
        return forma;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(fundo);
        getWindow().setNavigationBarColor(fundo);

        banco = new Banco();
        montarTela();
        atualizar();
    }

    void montarTela() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(fundo);

        painel = new LinearLayout(this);
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(dp(20), dp(22), dp(20), dp(30));

        scroll.addView(painel);
        setContentView(scroll);

        // CABEÇALHO

        TextView titulo = texto("DREW FINANCE", 25, branco);
        titulo.setGravity(Gravity.CENTER);
        painel.addView(titulo);

        TextView subtitulo = texto(
            "SEU CONTROLE FINANCEIRO",
            11, cinza
        );
        subtitulo.setGravity(Gravity.CENTER);
        painel.addView(subtitulo);

        espaco(25);

        // CARTÃO DE SALDO

        LinearLayout caixa = criarCard();
        caixa.setPadding(dp(20), dp(22), dp(20), dp(22));

        painel.addView(caixa);

        TextView label = texto(
            "SALDO DISPONÍVEL", 13, verde
        );
        label.setGravity(Gravity.CENTER);
        caixa.addView(label);

        saldoTexto = texto("R$ 0,00", 32, branco);
        saldoTexto.setGravity(Gravity.CENTER);
        saldoTexto.setPadding(0, dp(10), 0, dp(5));
        caixa.addView(saldoTexto);

        TextView legenda = texto(
            "Resumo das suas movimentações",
            12, cinza
        );
        legenda.setGravity(Gravity.CENTER);
        caixa.addView(legenda);

        espaco(20);

        // ENTRADAS E DESPESAS

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);

        painel.addView(linha);

        LinearLayout entradaCard = criarCard();
        entradaCard.setPadding(dp(12), dp(15), dp(12), dp(15));

        LinearLayout.LayoutParams entradaParams =
            new LinearLayout.LayoutParams(0, -2, 1);

        entradaParams.setMargins(0, 0, dp(7), 0);
        linha.addView(entradaCard, entradaParams);

        TextView entradaLabel = texto(
            "↑ ENTRADAS", 12, verde
        );
        entradaCard.addView(entradaLabel);

        entradasTexto = texto("R$ 0,00", 18, branco);
        entradaCard.addView(entradasTexto);

        LinearLayout despesaCard = criarCard();
        despesaCard.setPadding(dp(12), dp(15), dp(12), dp(15));

        LinearLayout.LayoutParams despesaParams =
            new LinearLayout.LayoutParams(0, -2, 1);

        despesaParams.setMargins(dp(7), 0, 0, 0);
        linha.addView(despesaCard, despesaParams);

        TextView despesaLabel = texto(
            "↓ DESPESAS", 12, vermelho
        );
        despesaCard.addView(despesaLabel);

        despesasTexto = texto("R$ 0,00", 18, branco);
        despesaCard.addView(despesasTexto);

        espaco(25);

        // BOTÕES

        botao(
            "＋  ADICIONAR ENTRADA",
            verde,
            fundo,
            () -> adicionar(true)
        );

        botao(
            "－  ADICIONAR DESPESA",
            card,
            branco,
            () -> adicionar(false)
        );

        botao(
            "GASTOS DIÁRIOS",
            card,
            verde,
            () -> adicionar(false)
        );

        espaco(25);

        // HISTÓRICO

        TextView tituloHistorico = texto(
            "ÚLTIMAS MOVIMENTAÇÕES", 18, branco
        );
        painel.addView(tituloHistorico);

        TextView descricaoHistorico = texto(
            "Acompanhe suas entradas e despesas",
            12, cinza
        );
        painel.addView(descricaoHistorico);

        espaco(10);

        historicoLista = new LinearLayout(this);
        historicoLista.setOrientation(
            LinearLayout.VERTICAL
        );

        painel.addView(historicoLista);
    }

    LinearLayout criarCard() {
        LinearLayout caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        caixa.setBackground(fundoArredondado(card, 18));
        caixa.setElevation(dp(3));
        return caixa;
    }

    TextView texto(String valor, int tamanho, int cor) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(dp(4), dp(7), dp(4), dp(7));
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
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(fundoArredondado(corFundo, 14));
        b.setPadding(dp(10), dp(9), dp(10), dp(9));
        b.setMinHeight(dp(55));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(6), 0, dp(6));

        painel.addView(b, p);

        b.setOnClickListener(v -> acao.run());
    }

    void adicionar(boolean entrada) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10), dp(5), dp(10), dp(5));

        EditText descricao = new EditText(this);
        descricao.setHint("Descrição (ex.: salário, mercado)");
        descricao.setTextColor(branco);
        descricao.setHintTextColor(cinza);
        layout.addView(descricao);

        EditText campo = new EditText(this);
        campo.setHint("Valor em reais");
        campo.setTextColor(branco);
        campo.setHintTextColor(cinza);
        campo.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(campo);

        new AlertDialog.Builder(this)
            .setTitle(entrada ? "Nova entrada" : "Nova despesa")
            .setView(layout)
            .setPositiveButton("SALVAR", (dialog, which) -> {
                try {
                    String raw = campo.getText().toString().trim();
                    raw = raw.replace("R$", "").replace(" ", "");

                    if (raw.contains(",")) {
                        raw = raw.replace(".", "")
                                 .replace(",", ".");
                    }

                    double valor = Double.parseDouble(raw);

                    if (valor <= 0) {
                        Toast.makeText(
                            this,
                            "Informe um valor maior que zero",
                            Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    String nome = descricao.getText()
                        .toString().trim();

                    if (nome.isEmpty()) {
                        nome = entrada ? "Entrada" : "Despesa";
                    }

                    banco.salvar(
                        nome, valor, entrada ? 1 : 0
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
                        "Digite um valor válido",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            })
            .setNegativeButton("CANCELAR", null)
            .show();
    }

    void atualizar() {
        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor c = db.rawQuery(
            "SELECT " +
            "SUM(CASE WHEN tipo=1 THEN valor ELSE 0 END), " +
            "SUM(CASE WHEN tipo=0 THEN valor ELSE 0 END) " +
            "FROM movimentacoes", null
        );

        double entradas = 0;
        double despesas = 0;

        if (c.moveToFirst()) {
            entradas = c.getDouble(0);
            despesas = c.getDouble(1);
        }

        c.close();

        saldoTexto.setText(dinheiro(entradas - despesas));
        entradasTexto.setText(dinheiro(entradas));
        despesasTexto.setText(dinheiro(despesas));

        Cursor h = db.rawQuery(
            "SELECT descricao, valor, tipo " +
            "FROM movimentacoes ORDER BY id DESC LIMIT 10",
            null
        );

        historicoLista.removeAllViews();

        if (h.getCount() == 0) {
            TextView vazio = texto(
                "Nenhuma movimentação registrada.",
                14, cinza
            );

            LinearLayout caixaVazia = criarCard();
            caixaVazia.setPadding(
                dp(15), dp(15), dp(15), dp(15)
            );
            caixaVazia.addView(vazio);
            historicoLista.addView(caixaVazia);
        }

        while (h.moveToNext()) {
            String nome = h.getString(0);
            double valor = h.getDouble(1);
            int tipo = h.getInt(2);

            LinearLayout item = criarCard();
            item.setPadding(
                dp(13), dp(9), dp(13), dp(9)
            );

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

            params.setMargins(0, dp(5), 0, dp(5));

            historicoLista.addView(item, params);

            LinearLayout linha = new LinearLayout(this);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            linha.setGravity(Gravity.CENTER_VERTICAL);

            item.addView(linha);

            TextView simbolo = texto(
                tipo == 1 ? "＋" : "－",
                22,
                tipo == 1 ? verde : vermelho
            );

            linha.addView(simbolo);

            TextView nomeTexto = texto(nome, 14, branco);

            LinearLayout.LayoutParams nomeParams =
                new LinearLayout.LayoutParams(0, -2, 1);

            nomeParams.setMargins(dp(8), 0, dp(5), 0);
            linha.addView(nomeTexto, nomeParams);

            TextView valorTexto = texto(
                dinheiro(valor),
                14,
                tipo == 1 ? verde : vermelho
            );

            linha.addView(valorTexto);
        }

        h.close();
    }

    class Banco extends SQLiteOpenHelper {

        Banco() {
            super(
                MainActivity.this,
                "financeiro_drew.db",
                null,
                1
            );
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(
                "CREATE TABLE movimentacoes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "descricao TEXT, " +
                "valor REAL, " +
                "tipo INTEGER, " +
                "data TEXT)"
            );
        }

        @Override
        public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion
        ) {
        }

        void salvar(
            String descricao,
            double valor,
            int tipo
        ) {
            SQLiteDatabase db = getWritableDatabase();

            ContentValues dados = new ContentValues();

            dados.put("descricao", descricao);
            dados.put("valor", valor);
            dados.put("tipo", tipo);

            dados.put(
                "data",
                new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
                ).format(new Date())
            );

            db.insert("movimentacoes", null, dados);
        }
    }
}
