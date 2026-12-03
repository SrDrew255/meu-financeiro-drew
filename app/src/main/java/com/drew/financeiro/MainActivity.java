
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

    int fundo = Color.rgb(12,17,24);
    int card = Color.rgb(25,35,42);
    int verde = Color.rgb(0,210,125);
    int vermelho = Color.rgb(240,90,100);
    int branco = Color.WHITE;
    int cinza = Color.rgb(155,170,180);
    int azul = Color.rgb(65,145,255);
    int roxo = Color.rgb(145,90,230);

    LinearLayout painel, historicoLista;
    TextView totalDespesasTexto, entradasTexto,
        despesasTexto, saldoTexto, pendentesTexto,
        pagasTexto, rendaTexto, imprevistosTexto;

    GraficoCategorias graficoCategorias;
    GraficoMensal graficoMensal;

    Banco banco;
    SharedPreferences preferencias;

    String mesAtual, mesNome;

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
        painel.setPadding(dp(18),dp(22),dp(18),dp(30));

        scroll.addView(painel);
        setContentView(scroll);

        TextView titulo = texto("Meu Financeiro",26,branco);
        titulo.setGravity(Gravity.CENTER);
        painel.addView(titulo);

        TextView subtitulo = texto(
            "DREW • Painel financeiro",13,cinza
        );
        subtitulo.setGravity(Gravity.CENTER);
        painel.addView(subtitulo);

        TextView mes = texto(
            mesNome.toUpperCase(new Locale("pt","BR")),
            11,azul
        );
        mes.setGravity(Gravity.CENTER);
        painel.addView(mes);

        espaco(18);

        LinearLayout principal = criarCard();
        principal.setPadding(dp(18),dp(18),dp(18),dp(18));
        painel.addView(principal);

        principal.addView(texto(
            "TOTAL DE DESPESAS NO MÊS",13,vermelho
        ));

        totalDespesasTexto = texto("R$ 0,00",30,branco);
        principal.addView(totalDespesasTexto);

        principal.addView(texto(
            "Inclui despesas e imprevistos",12,cinza
        ));

        espaco(12);

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(linha);

        LinearLayout receitaCard = criarCard();
        receitaCard.setPadding(dp(12),dp(12),dp(12),dp(12));

        LinearLayout.LayoutParams p1 =
            new LinearLayout.LayoutParams(0,-2,1);
        p1.setMargins(0,0,dp(6),0);
        linha.addView(receitaCard,p1);

        receitaCard.addView(texto("↑ RECEITAS",12,verde));
        entradasTexto = texto("R$ 0,00",17,branco);
        receitaCard.addView(entradasTexto);

        LinearLayout despesaCard = criarCard();
        despesaCard.setPadding(dp(12),dp(12),dp(12),dp(12));

        LinearLayout.LayoutParams p2 =
            new LinearLayout.LayoutParams(0,-2,1);
        p2.setMargins(dp(6),0,0,0);
        linha.addView(despesaCard,p2);

        despesaCard.addView(texto("↓ DESPESAS",12,vermelho));
        despesasTexto = texto("R$ 0,00",17,branco);
        despesaCard.addView(despesasTexto);

        espaco(10);

        LinearLayout saldoCard = criarCard();
        saldoCard.setPadding(dp(14),dp(12),dp(14),dp(12));
        painel.addView(saldoCard);

        saldoCard.addView(texto("SALDO DO MÊS",12,azul));
        saldoTexto = texto("R$ 0,00",21,branco);
        saldoCard.addView(saldoTexto);

        espaco(10);

        LinearLayout rendaCard = criarCard();
        rendaCard.setPadding(dp(14),dp(12),dp(14),dp(12));
        painel.addView(rendaCard);

        rendaCard.addView(texto(
            "RENDA MENSAL CADASTRADA",12,verde
        ));

        rendaTexto = texto("R$ 0,00",19,branco);
        rendaCard.addView(rendaTexto);

        Button editarRenda = new Button(this);
        editarRenda.setText("EDITAR RENDA MENSAL");
        editarRenda.setAllCaps(false);
        rendaCard.addView(editarRenda);
        editarRenda.setOnClickListener(v -> editarRendaMensal());

        espaco(10);

        LinearLayout imprevistoCard = criarCard();
        imprevistoCard.setPadding(dp(14),dp(12),dp(14),dp(12));
        painel.addView(imprevistoCard);

        imprevistoCard.addView(texto(
            "⚠️ TOTAL DE IMPREVISTOS NO MÊS",13,roxo
        ));

        imprevistosTexto = texto("R$ 0,00",21,branco);
        imprevistoCard.addView(imprevistosTexto);

        espaco(18);

        painel.addView(texto(
            "GASTOS POR CATEGORIA",18,branco
        ));
        painel.addView(texto(
            "Distribuição das despesas deste mês",12,cinza
        ));

        graficoCategorias = new GraficoCategorias();
        graficoCategorias.setLayoutParams(
            new LinearLayout.LayoutParams(-1,dp(245))
        );
        painel.addView(graficoCategorias);

        espaco(18);

        painel.addView(texto(
            "EVOLUÇÃO FINANCEIRA",18,branco
        ));
        painel.addView(texto(
            "Comparação de receitas e despesas",12,cinza
        ));

        graficoMensal = new GraficoMensal();
        graficoMensal.setLayoutParams(
            new LinearLayout.LayoutParams(-1,dp(220))
        );
        painel.addView(graficoMensal);

        espaco(18);

        painel.addView(texto("CONTAS A PAGAR",18,branco));

        LinearLayout contasLinha = new LinearLayout(this);
        contasLinha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(contasLinha);

        LinearLayout pendenteCard = criarCard();
        pendenteCard.setPadding(dp(12),dp(12),dp(12),dp(12));

        LinearLayout.LayoutParams cp1 =
            new LinearLayout.LayoutParams(0,-2,1);
        cp1.setMargins(0,0,dp(6),0);
        contasLinha.addView(pendenteCard,cp1);

        pendenteCard.addView(texto("PENDENTES",11,azul));
        pendentesTexto = texto("R$ 0,00",16,branco);
        pendenteCard.addView(pendentesTexto);

        LinearLayout pagaCard = criarCard();
        pagaCard.setPadding(dp(12),dp(12),dp(12),dp(12));

        LinearLayout.LayoutParams cp2 =
            new LinearLayout.LayoutParams(0,-2,1);
        cp2.setMargins(dp(6),0,0,0);
        contasLinha.addView(pagaCard,cp2);

        pagaCard.addView(texto("PAGAS",11,verde));
        pagasTexto = texto("R$ 0,00",16,branco);
        pagaCard.addView(pagasTexto);

        espaco(18);

        painel.addView(texto("MOVIMENTAÇÕES",18,branco));

        botao("＋ ADICIONAR ENTRADA",verde,fundo,
            () -> adicionar(true));

        botao("－ ADICIONAR DESPESA",card,branco,
            () -> adicionar(false));

        botao("⚠️ REGISTRAR IMPREVISTO",roxo,branco,
            () -> adicionarImprevisto());

        botao("VER HISTÓRICO DE IMPREVISTOS",card,roxo,
            () -> verImprevistos());

        botao("CONTAS A PAGAR",card,azul,
            () -> verContas());

        botao("＋ CADASTRAR CONTA",card,branco,
            () -> cadastrarConta());

        espaco(18);

        painel.addView(texto(
            "ÚLTIMAS MOVIMENTAÇÕES",18,branco
        ));

        historicoLista = new LinearLayout(this);
        historicoLista.setOrientation(LinearLayout.VERTICAL);
        painel.addView(historicoLista);
    }

    LinearLayout criarCard() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(forma(card,17));
        c.setElevation(dp(3));
        return c;
    }

    TextView texto(String valor,int tamanho,int cor) {
        TextView t = new TextView(this);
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

    void botao(String nome,int corFundo,int corTexto,Runnable acao) {
        Button b = new Button(this);
        b.setText(nome);
        b.setTextColor(corTexto);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTypeface(null,Typeface.BOLD);
        b.setBackground(forma(corFundo,14));
        b.setMinHeight(dp(52));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);
        p.setMargins(0,dp(5),0,dp(5));

        painel.addView(b,p);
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

    EditText campo(String dica,int tipo) {
        EditText e = new EditText(this);
        e.setHint(dica);
        e.setTextColor(branco);
        e.setHintTextColor(cinza);
        e.setInputType(tipo);
        return e;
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

    void editarRendaMensal() {
        EditText valor = campo(
            "Quanto você recebe por mês?",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        double atual = preferencias.getFloat("renda_mensal",0);
        if(atual > 0) valor.setText(String.valueOf(atual));

        new AlertDialog.Builder(this)
            .setTitle("Editar renda mensal")
            .setMessage(
                "Valor informativo. Não será lançado novamente como entrada."
            )
            .setView(valor)
            .setPositiveButton("SALVAR",(d,w) -> {
                try {
                    double renda = lerValor(valor.getText().toString());
                    if(renda < 0) throw new Exception();

                    preferencias.edit()
                        .putFloat("renda_mensal",(float)renda)
                        .apply();

                    atualizar();
                    Toast.makeText(this,
                        "Renda atualizada!",
                        Toast.LENGTH_SHORT).show();

                } catch(Exception e) {
                    Toast.makeText(this,
                        "Informe um valor válido.",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("CANCELAR",null)
            .show();
    }

    void adicionar(boolean entrada) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10),dp(5),dp(10),dp(5));

        EditText descricao = campo(
            "Descrição",InputType.TYPE_CLASS_TEXT
        );
        layout.addView(descricao);

        EditText valor = campo(
            "Valor em reais",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(valor);

        Spinner categoria = null;

        if(!entrada) {
            layout.addView(texto(
                "Escolha onde foi o gasto",13,cinza
            ));
            categoria = criarSpinner(categorias);
            layout.addView(categoria);
        }

        final Spinner seletor = categoria;

        new AlertDialog.Builder(this)
            .setTitle(entrada ? "Nova entrada":"Nova despesa")
            .setView(layout)
            .setPositiveButton("SALVAR",(d,w) -> {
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

                    Toast.makeText(this,
                        "Movimentação salva!",
                        Toast.LENGTH_SHORT).show();

                } catch(Exception e) {
                    Toast.makeText(this,
                        "Confira o valor informado.",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("CANCELAR",null)
            .show();
    }

    void adicionarImprevisto() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10),dp(5),dp(10),dp(5));

        EditText descricao = campo(
            "O que aconteceu?",
            InputType.TYPE_CLASS_TEXT
        );
        layout.addView(descricao);

        EditText valor = campo(
            "Valor do imprevisto",
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        layout.addView(valor);

        new AlertDialog.Builder(this)
            .setTitle("Registrar imprevisto")
            .setMessage("Esse valor será incluído nas despesas do mês.")
            .setView(layout)
            .setPositiveButton("SALVAR",(d,w) -> {
                try {
                    String nome = descricao.getText().toString().trim();
                    double quantia = lerValor(valor.getText().toString());

                    if(nome.isEmpty() || quantia <= 0) {
                        throw new Exception();
                    }

                    banco.salvar(nome,quantia,0,"Imprevistos");
                    atualizar();

                    Toast.makeText(this,
                        "Imprevisto registrado!",
                        Toast.LENGTH_SHORT).show();

                } catch(Exception e) {
                    Toast.makeText(this,
                        "Confira os dados informados.",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("CANCELAR",null)
            .show();
    }

    void verImprevistos() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding(dp(12),dp(8),dp(12),dp(8));
        scroll.addView(lista);

        Cursor c = banco.getReadableDatabase().rawQuery(
            "SELECT id,descricao,valor,data FROM movimentacoes " +
            "WHERE tipo=0 AND categoria='Imprevistos' " +
            "AND data LIKE ? ORDER BY id DESC",
            new String[]{mesAtual+"%"}
        );

        double total = 0;

        while(c.moveToNext()) {
            int id = c.getInt(0);
            String nome = c.getString(1);
            double valor = c.getDouble(2);
            String data = c.getString(3);

            total += valor;

            LinearLayout item = criarCard();
            item.setPadding(dp(12),dp(10),dp(12),dp(10));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1,-2);
            p.setMargins(0,dp(5),0,dp(5));
            lista.addView(item,p);

            item.addView(texto(nome,15,branco));
            item.addView(texto(dinheiro(valor),15,vermelho));
            item.addView(texto(data,11,cinza));

            Button excluir = new Button(this);
            excluir.setText("EXCLUIR IMPREVISTO");
            excluir.setAllCaps(false);
            item.addView(excluir);

            excluir.setOnClickListener(v ->
                confirmarExclusao(id,nome)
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
            "TOTAL: "+dinheiro(total),17,roxo
        );

        lista.addView(totalTexto,0);

        new AlertDialog.Builder(this)
            .setTitle("HISTÓRICO DE IMPREVISTOS")
            .setView(scroll)
            .setPositiveButton("FECHAR",null)
            .show();
    }

    void confirmarExclusao(int id,String nome) {
        new AlertDialog.Builder(this)
            .setTitle("Excluir movimentação?")
            .setMessage(
                "Deseja realmente excluir \""+nome+"\"? Esta ação não pode ser desfeita."
            )
            .setPositiveButton("EXCLUIR",(d,w) -> {
                banco.excluirMovimentacao(id);
                atualizar();

                Toast.makeText(this,
                    "Movimentação excluída!",
                    Toast.LENGTH_SHORT).show();

                verImprevistos();
            })
            .setNegativeButton("CANCELAR",null)
            .show();
    }

    void cadastrarConta() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10),dp(5),dp(10),dp(5));

        EditText descricao = campo(
            "Nome da conta",InputType.TYPE_CLASS_TEXT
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

        layout.addView(texto("Categoria da conta",13,cinza));
        Spinner categoria = criarSpinner(categorias);
        layout.addView(categoria);

        new AlertDialog.Builder(this)
            .setTitle("Cadastrar conta")
            .setView(layout)
            .setPositiveButton("SALVAR",(d,w) -> {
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

                    Toast.makeText(this,
                        "Conta cadastrada!",
                        Toast.LENGTH_SHORT).show();

                } catch(Exception e) {
                    Toast.makeText(this,
                        "Confira os dados informados.",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("CANCELAR",null)
            .show();
    }

    void verContas() {
        ScrollView scroll = new ScrollView(this);

        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding(dp(12),dp(8),dp(12),dp(8));
        scroll.addView(lista);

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

            item.addView(texto(nome,15,branco));
            item.addView(texto(
                dinheiro(valor),14,pago == 1 ? verde:vermelho
            ));
            item.addView(texto("Categoria: "+categoria,12,cinza));
            item.addView(texto("Vencimento: "+data,12,cinza));

            if(pago == 1) {
                item.addView(texto("PAGA",12,verde));
            } else {
                Button pagar = new Button(this);
                pagar.setText("MARCAR COMO PAGA");
                pagar.setTextSize(11);
                pagar.setAllCaps(false);
                item.addView(pagar);

                pagar.setOnClickListener(v -> {
                    banco.pagarConta(id);
                    atualizar();

                    Toast.makeText(this,
                        "Conta marcada como paga!",
                        Toast.LENGTH_SHORT).show();

                    verContas();
                });
            }
        }

        c.close();

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("CONTAS A PAGAR")
            .setView(scroll)
            .setPositiveButton("FECHAR",null)
            .setNeutralButton("＋ NOVA CONTA",null)
            .create();

        dialog.setOnShowListener(v -> {
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                .setOnClickListener(x -> {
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
        saldoTexto.setText(dinheiro(entradas-despesas));

        double renda = preferencias.getFloat("renda_mensal",0);
        rendaTexto.setText(dinheiro(renda));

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

        if(graficoCategorias != null) graficoCategorias.invalidate();
        if(graficoMensal != null) graficoMensal.invalidate();
    }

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

            linha.addView(texto(
                tipo == 1 ? "＋":"－",
                22,tipo == 1 ? verde:vermelho
            ));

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

            Button excluir = new Button(this);
            excluir.setText("EXCLUIR MOVIMENTAÇÃO");
            excluir.setAllCaps(false);
            excluir.setTextSize(11);
            item.addView(excluir);

            excluir.setOnClickListener(v ->
                confirmarExclusaoGeral(id,nome)
            );
        }

        h.close();
    }

    void confirmarExclusaoGeral(int id,String nome) {
        new AlertDialog.Builder(this)
            .setTitle("Excluir movimentação?")
            .setMessage(
                "Deseja excluir \""+nome+"\" permanentemente?"
            )
            .setPositiveButton("EXCLUIR",(d,w) -> {
                banco.excluirMovimentacao(id);
                atualizar();

                Toast.makeText(this,
                    "Movimentação excluída!",
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("CANCELAR",null)
            .show();
    }

    class GraficoCategorias extends View {
        Paint tinta = new Paint(Paint.ANTI_ALIAS_FLAG);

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
                "GROUP BY categoria ORDER BY SUM(valor) DESC LIMIT 5",
                new String[]{mesAtual+"%"}
            );

            while(c.moveToNext()) {
                nomes.add(c.isNull(0) ? "Outros gastos":c.getString(0));
                valores.add(c.getDouble(1));
            }
            c.close();

            float largura = getWidth();
            float altura = getHeight();

            if(nomes.size() == 0) {
                tinta.setColor(cinza);
                tinta.setTextSize(dp(13));
                canvas.drawText(
                    "Adicione despesas para visualizar o gráfico",
                    dp(8),altura/2,tinta
                );
                return;
            }

            double maior = valores.get(0);
            if(maior <= 0) maior = 1;

            float topo = dp(8);
            float espaco = dp(45);
            float inicio = dp(5);
            float barraMax = largura-dp(115);

            for(int i=0;i<nomes.size();i++) {
                float y = topo+i*espaco;
                double valor = valores.get(i);

                tinta.setColor(branco);
                tinta.setTextSize(dp(11));
                canvas.drawText(
                    nomes.get(i),inicio,y+dp(10),tinta
                );

                tinta.setColor(card);
                canvas.drawRoundRect(
                    inicio,y+dp(16),
                    inicio+barraMax,y+dp(29),
                    dp(6),dp(6),tinta
                );

                float tamanho = (float)(barraMax*valor/maior);

                tinta.setColor(verde);
                canvas.drawRoundRect(
                    inicio,y+dp(16),
                    inicio+tamanho,y+dp(29),
                    dp(6),dp(6),tinta
                );

                tinta.setColor(branco);
                tinta.setTextSize(dp(10));
                canvas.drawText(
                    dinheiro(valor),
                    inicio+barraMax+dp(5),y+dp(27),tinta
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
                    centro+barra+dp(2),base,
                    dp(3),dp(3),tinta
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

                    db.insert("movimentacoes",null,movimento);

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
