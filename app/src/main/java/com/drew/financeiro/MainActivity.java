
package com.drew.financeiro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.text.InputType;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    int fundo = Color.rgb(12, 14, 18);
    int card = Color.rgb(25, 28, 35);
    int dourado = Color.rgb(220, 180, 90);
    int verde = Color.rgb(0, 210, 125);
    int vermelho = Color.rgb(240, 85, 85);

    LinearLayout painel;
    TextView saldoTexto, entradasTexto, despesasTexto;
    TextView historicoTexto;

    Banco banco;

    String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(
            new Locale("pt", "BR")
        ).format(valor);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        banco = new Banco();
        montarTela();
        atualizar();
    }

    void montarTela() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(fundo);

        painel = new LinearLayout(this);
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(24, 30, 24, 30);

        scroll.addView(painel);
        setContentView(scroll);

        TextView titulo = texto("MEU FINANCEIRO DREW", 25, dourado);
        titulo.setGravity(Gravity.CENTER);
        painel.addView(titulo);

        TextView subtitulo = texto("CONTROLE FINANCEIRO INTELIGENTE", 12, Color.WHITE);
        subtitulo.setGravity(Gravity.CENTER);
        painel.addView(subtitulo);

        espaco(25);

        LinearLayout caixa = new LinearLayout(this);
        caixa.setOrientation(LinearLayout.VERTICAL);
        caixa.setPadding(20, 20, 20, 20);
        caixa.setBackgroundColor(card);
        painel.addView(caixa);

        TextView label = texto("SALDO TOTAL", 14, dourado);
        label.setGravity(Gravity.CENTER);
        caixa.addView(label);

        saldoTexto = texto("R$ 0,00", 32, Color.WHITE);
        saldoTexto.setGravity(Gravity.CENTER);
        caixa.addView(saldoTexto);

        espaco(20);

        entradasTexto = texto("ENTRADAS: R$ 0,00", 17, verde);
        painel.addView(entradasTexto);

        despesasTexto = texto("DESPESAS: R$ 0,00", 17, vermelho);
        painel.addView(despesasTexto);

        espaco(25);

        botao("＋  ADICIONAR ENTRADA", verde, () -> adicionar(true));
        botao("－  ADICIONAR DESPESA", dourado, () -> adicionar(false));
        botao("GASTOS DIÁRIOS", Color.WHITE, () -> adicionar(false));

        espaco(25);

        TextView tituloHistorico = texto("ÚLTIMAS MOVIMENTAÇÕES", 18, dourado);
        painel.addView(tituloHistorico);

        historicoTexto = texto("Nenhuma movimentação registrada.", 14, Color.WHITE);
        painel.addView(historicoTexto);
    }

    TextView texto(String valor, int tamanho, int cor) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(8, 12, 8, 12);
        return t;
    }

    void espaco(int altura) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
            1, altura
        ));
        painel.addView(v);
    }

    void botao(String nome, int cor, Runnable acao) {
        Button b = new Button(this);
        b.setText(nome);
        b.setTextColor(fundo);
        b.setTextSize(14);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(cor)
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                -1, -2
            );
        p.setMargins(0, 7, 0, 7);
        painel.addView(b, p);

        b.setOnClickListener(v -> acao.run());
    }

    void adicionar(boolean entrada) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(10, 5, 10, 5);

        EditText descricao = new EditText(this);
        descricao.setHint("Descrição (ex.: salário, mercado)");
        descricao.setTextColor(Color.WHITE);
        descricao.setHintTextColor(Color.GRAY);
        layout.addView(descricao);

        EditText campo = new EditText(this);
        campo.setHint("Valor em reais");
        campo.setTextColor(Color.WHITE);
        campo.setHintTextColor(Color.GRAY);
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
                        raw = raw.replace(".", "").replace(",", ".");
                    }

                    double valor = Double.parseDouble(raw);

                    if (valor <= 0) {
                        Toast.makeText(this, "Informe um valor maior que zero", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String nome = descricao.getText().toString().trim();
                    if (nome.isEmpty()) nome = entrada ? "Entrada" : "Despesa";

                    banco.salvar(nome, valor, entrada ? 1 : 0);

                    atualizar();

                    Toast.makeText(this, "Movimentação salva!", Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Toast.makeText(this, "Digite um valor válido", Toast.LENGTH_SHORT).show();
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
        entradasTexto.setText("ENTRADAS: " + dinheiro(entradas));
        despesasTexto.setText("DESPESAS: " + dinheiro(despesas));

        Cursor h = db.rawQuery(
            "SELECT descricao, valor, tipo FROM movimentacoes ORDER BY id DESC LIMIT 10",
            null
        );

        StringBuilder lista = new StringBuilder();

        while (h.moveToNext()) {
            String nome = h.getString(0);
            double valor = h.getDouble(1);
            int tipo = h.getInt(2);

            lista.append(tipo == 1 ? "＋ " : "－ ");
            lista.append(nome);
            lista.append("\n");
            lista.append(dinheiro(valor));
            lista.append("\n\n");
        }

        h.close();

        if (lista.length() == 0) {
            historicoTexto.setText("Nenhuma movimentação registrada.");
        } else {
            historicoTexto.setText(lista.toString());
        }
    }

    class Banco extends SQLiteOpenHelper {

        Banco() {
            super(MainActivity.this, "financeiro_drew.db", null, 1);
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
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        }

        void salvar(String descricao, double valor, int tipo) {
            SQLiteDatabase db = getWritableDatabase();

            ContentValues dados = new ContentValues();
            dados.put("descricao", descricao);
            dados.put("valor", valor);
            dados.put("tipo", tipo);
            dados.put("data", new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss", Locale.getDefault()
            ).format(new Date()));

            db.insert("movimentacoes", null, dados);
        }
    }
}
