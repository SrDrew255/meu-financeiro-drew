
package com.drew.financeiro;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {

    double saldo = 0;
    double entradas = 0;
    double despesas = 0;

    LinearLayout painel;
    TextView saldoTexto, entradasTexto, despesasTexto;

    int fundo = Color.rgb(12, 14, 18);
    int verde = Color.rgb(0, 230, 130);
    int dourado = Color.rgb(220, 180, 90);

    String dinheiro(double valor) {
        return NumberFormat.getCurrencyInstance(
            new Locale("pt", "BR")
        ).format(valor);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        painel = new LinearLayout(this);
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(24, 30, 24, 30);
        painel.setBackgroundColor(fundo);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(painel);
        setContentView(scroll);

        TextView titulo = texto("MEU FINANCEIRO DREW", 24, verde);
        titulo.setGravity(Gravity.CENTER);
        painel.addView(titulo);

        TextView subtitulo = texto("CONTROLE FINANCEIRO", 12, dourado);
        subtitulo.setGravity(Gravity.CENTER);
        painel.addView(subtitulo);

        adicionarEspaco();

        saldoTexto = texto("SALDO TOTAL\nR$ 0,00", 27, Color.WHITE);
        saldoTexto.setGravity(Gravity.CENTER);
        painel.addView(saldoTexto);

        adicionarEspaco();

        entradasTexto = texto("ENTRADAS: R$ 0,00", 18, verde);
        painel.addView(entradasTexto);

        despesasTexto = texto("DESPESAS: R$ 0,00", 18, Color.RED);
        painel.addView(despesasTexto);

        adicionarEspaco();

        botao("＋ ADICIONAR ENTRADA", verde, () -> adicionar(true));
        botao("－ ADICIONAR DESPESA", dourado, () -> adicionar(false));
        botao("GASTOS DIÁRIOS", Color.WHITE, () -> adicionar(false));

        atualizar();
    }

    TextView texto(String valor, int tamanho, int cor) {
        TextView t = new TextView(this);
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(8, 14, 8, 14);
        return t;
    }

    void adicionarEspaco() {
        TextView espaco = new TextView(this);
        espaco.setHeight(25);
        painel.addView(espaco);
    }

    void botao(String nome, int cor, Runnable acao) {
        Button b = new Button(this);
        b.setText(nome);
        b.setTextColor(fundo);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(cor)
        );
        painel.addView(b);
        b.setOnClickListener(v -> acao.run());
    }

    void adicionar(boolean entrada) {
        EditText campo = new EditText(this);
        campo.setHint("Valor em reais");
        campo.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        campo.setSingleLine(true);

        new AlertDialog.Builder(this)
            .setTitle(entrada ? "Nova entrada" : "Nova despesa")
            .setView(campo)
            .setPositiveButton("Salvar", (dialog, which) -> {
                try {
                    String valor = campo.getText().toString()
                        .replace(",", ".");
                    double numero = Double.parseDouble(valor);

                    if (numero <= 0) return;

                    if (entrada) {
                        entradas += numero;
                    } else {
                        despesas += numero;
                    }

                    saldo = entradas - despesas;
                    atualizar();

                } catch (Exception e) {
                    Toast.makeText(this,
                        "Digite um valor válido",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }

    void atualizar() {
        saldoTexto.setText("SALDO TOTAL\n" + dinheiro(saldo));
        entradasTexto.setText("ENTRADAS: " + dinheiro(entradas));
        despesasTexto.setText("DESPESAS: " + dinheiro(despesas));
    }
}
