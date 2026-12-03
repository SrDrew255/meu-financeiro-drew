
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
import android.text.InputType;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.ArrayList;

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
    TextView saldoTexto, entradasTexto, despesasTexto;
    TextView pendentesTexto;
    Grafico grafico;

    Banco banco;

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

    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);

        getWindow().setStatusBarColor(fundo);
        getWindow().setNavigationBarColor(fundo);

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
        painel.setPadding(dp(18), dp(22), dp(18), dp(30));

        scroll.addView(painel);
        setContentView(scroll);

        TextView titulo = texto("DREW FINANCE", 26, branco);
        titulo.setGravity(Gravity.CENTER);
        painel.addView(titulo);

        TextView subtitulo = texto(
            "SEU CONTROLE FINANCEIRO",
            11, cinza
        );
        subtitulo.setGravity(Gravity.CENTER);
        painel.addView(subtitulo);

        espaco(22);

        LinearLayout caixa = criarCard();
        caixa.setPadding(dp(18), dp(20), dp(18), dp(20));
        painel.addView(caixa);

        TextView label = texto(
            "SALDO DISPONÍVEL", 13, verde
        );
        label.setGravity(Gravity.CENTER);
        caixa.addView(label);

        saldoTexto = texto("R$ 0,00", 32, branco);
        saldoTexto.setGravity(Gravity.CENTER);
        caixa.addView(saldoTexto);

        TextView legenda = texto(
            "Entradas menos despesas registradas",
            12, cinza
        );
        legenda.setGravity(Gravity.CENTER);
        caixa.addView(legenda);

        espaco(15);

        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        painel.addView(linha);

        LinearLayout entradaCard = criarCard();
        entradaCard.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout.LayoutParams p1 =
            new LinearLayout.LayoutParams(0, -2, 1);
        p1.setMargins(0, 0, dp(6), 0);
        linha.addView(entradaCard, p1);

        entradaCard.addView(
            texto("↑ ENTRADAS", 12, verde)
        );
        entradasTexto = texto("R$ 0,00", 17, branco);
        entradaCard.addView(entradasTexto);

        LinearLayout despesaCard = criarCard();
        despesaCard.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout.LayoutParams p2 =
            new LinearLayout.LayoutParams(0, -2, 1);
        p2.setMargins(dp(6), 0, 0, 0);
        linha.addView(despesaCard, p2);

        despesaCard.addView(
            texto("↓ DESPESAS", 12, vermelho)
        );
        despesasTexto = texto("R$ 0,00", 17, branco);
        despesaCard.addView(despesasTexto);

        espaco(10);

        LinearLayout pendenteCard = criarCard();
        pendenteCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        painel.addView(pendenteCard);

        pendenteCard.addView(
            texto("CONTAS PENDENTES", 12, azul)
        );

        pendentesTexto = texto("R$ 0,00", 19, branco);
        pendenteCard.addView(pendentesTexto);

        espaco(22);

        painel.addView(
            texto("MOVIMENTAÇÕES", 18, branco)
        );

        botao("＋ ADICIONAR ENTRADA",
            verde, fundo, () -> adicionar(true));

        botao("－ ADICIONAR DESPESA",
            card, branco, () -> adicionar(false));

        botao("CONTAS A PAGAR",
            card, azul, () -> verContas());

        botao("＋ CADASTRAR CONTA",
            card, branco, () -> cadastrarConta());

        espaco(20);

        painel.addView(
            texto("GASTOS POR CATEGORIA", 18, branco)
        );

        painel.addView(
            texto("Visualização das suas despesas",
                12, cinza)
        );

        espaco(8);

        grafico = new Grafico();
        grafico.setLayoutParams(
            new LinearLayout.LayoutParams(-1, dp(220))
        );
        painel.addView(grafico);

        espaco(20);

        painel.addView(
            texto("ÚLTIMAS MOVIMENTAÇÕES", 18, branco)
        );

        painel.addView(
            texto("Acompanhe seus registros recentes",
                12, cinza)
        );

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

    void adicionar(boolean entrada) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(10), dp(5), dp(10), dp(5));

        EditText descricao = campo(
            "Descrição", InputType.TYPE_CLASS_TEXT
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
            TextView label = texto(
                "Categoria da despesa", 13, cinza
            );
            layout.addView(label);

            categoria = criarSpinner(categorias);
            layout.addView(categoria);
        }

        final Spinner seletor = categoria;

        new AlertDialog.Builder(this)
            .setTitle(entrada ? "Nova entrada" : "Nova despesa")
            .setView(layout)
            .setPositiveButton("SALVAR", (d, w) -> {
                try {
                    double v = lerValor(
                        valor.getText().toString()
                    );

                    if (v <= 0) {
                        Toast.makeText(this,
                            "Informe um valor maior que zero",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String nome = descricao.getText()
                        .toString().trim();

                    if (nome.isEmpty()) {
                        nome = entrada ? "Entrada" : "Despesa";
                    }

                    String cat = entrada
                        ? "Entrada"
                        : seletor.getSelectedItem().toString();

                    banco.salvar(nome, v,
                        entrada ? 1 : 0, cat);

                    atualizar();

                    Toast.makeText(this,
                        "Movimentação salva!",
                        Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Toast.makeText(this,
                        "Digite um valor válido",
                        Toast.LENGTH_SHORT).show();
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

                    if (nome.isEmpty() || v <= 0 ||
                        data.isEmpty()) {
                        Toast.makeText(this,
                            "Preencha todos os campos",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    banco.salvarConta(
                        nome, v, data,
                        categoria.getSelectedItem().toString()
                    );

                    atualizar();

                    Toast.makeText(this,
                        "Conta cadastrada!",
                        Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Toast.makeText(this,
                        "Confira o valor informado",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("CANCELAR", null)
            .show();
    }

    void verContas() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding(dp(12), dp(8), dp(12), dp(8));
        scroll.addView(lista);

        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor c = db.rawQuery(
            "SELECT id, descricao, valor, vencimento, pago " +
            "FROM contas ORDER BY pago ASC, id DESC",
            null
        );

        if (c.getCount() == 0) {
            lista.addView(texto(
                "Nenhuma conta cadastrada.",
                14, cinza
            ));
        }

        while (c.moveToNext()) {
            int id = c.getInt(0);
            String nome = c.getString(1);
            double valor = c.getDouble(2);
            String data = c.getString(3);
            int pago = c.getInt(4);

            LinearLayout item = criarCard();
            item.setPadding(dp(12), dp(10), dp(12), dp(10));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, dp(5), 0, dp(5));
            lista.addView(item, p);

            item.addView(texto(nome, 15, branco));
            item.addView(texto(
                dinheiro(valor), 14, vermelho
            ));
            item.addView(texto(
                "Vencimento: " + data,
                12, cinza
            ));

            if (pago == 1) {
                item.addView(texto(
                    "PAGA", 12, verde
                ));
            } else {
                Button pagar = new Button(this);
                pagar.setText("MARCAR COMO PAGA");
                pagar.setTextSize(11);
                pagar.setAllCaps(false);
                item.addView(pagar);

                pagar.setOnClickListener(v -> {
                    banco.pagarConta(id, nome, valor);
                    atualizar();
                    Toast.makeText(this,
                        "Conta marcada como paga!",
                        Toast.LENGTH_SHORT).show();
                    verContas();
                });
            }
        }

        c.close();

        new AlertDialog.Builder(this)
            .setTitle("CONTAS A PAGAR")
            .setView(scroll)
            .setPositiveButton("FECHAR", null)
            .setNeutralButton("＋ NOVA CONTA",
                (d, w) -> cadastrarConta())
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
            entradas = c.isNull(0) ? 0 : c.getDouble(0);
            despesas = c.isNull(1) ? 0 : c.getDouble(1);
        }
        c.close();

        saldoTexto.setText(dinheiro(entradas - despesas));
        entradasTexto.setText(dinheiro(entradas));
        despesasTexto.setText(dinheiro(despesas));

        Cursor contas = db.rawQuery(
            "SELECT SUM(valor) FROM contas WHERE pago=0",
            null
        );

        double pendentes = 0;
        if (contas.moveToFirst() && !contas.isNull(0)) {
            pendentes = contas.getDouble(0);
        }
        contas.close();

        pendentesTexto.setText(dinheiro(pendentes));

        atualizarHistorico();
        if (grafico != null) grafico.invalidate();
    }

    void atualizarHistorico() {
        SQLiteDatabase db = banco.getReadableDatabase();

        Cursor h = db.rawQuery(
            "SELECT descricao, valor, tipo, categoria " +
            "FROM movimentacoes ORDER BY id DESC LIMIT 10",
            null
        );

        historicoLista.removeAllViews();

        if (h.getCount() == 0) {
            LinearLayout vazio = criarCard();
            vazio.setPadding(dp(12), dp(12), dp(12), dp(12));
            vazio.addView(texto(
                "Nenhuma movimentação registrada.",
                14, cinza
            ));
            historicoLista.addView(vazio);
        }

        while (h.moveToNext()) {
            String nome = h.getString(0);
            double valor = h.getDouble(1);
            int tipo = h.getInt(2);
            String categoria = h.getString(3);

            LinearLayout item = criarCard();
            item.setPadding(dp(12), dp(8), dp(12), dp(8));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);
            p.setMargins(0, dp(4), 0, dp(4));
            historicoLista.addView(item, p);

            LinearLayout linha = new LinearLayout(this);
            linha.setGravity(Gravity.CENTER_VERTICAL);
            linha.setOrientation(LinearLayout.HORIZONTAL);
            item.addView(linha);

            TextView simbolo = texto(
                tipo == 1 ? "＋" : "－",
                22, tipo == 1 ? verde : vermelho
            );
            linha.addView(simbolo);

            TextView nomeTexto = texto(nome, 14, branco);
            LinearLayout.LayoutParams np =
                new LinearLayout.LayoutParams(0, -2, 1);
            np.setMargins(dp(8), 0, dp(5), 0);
            linha.addView(nomeTexto, np);

            linha.addView(texto(
                dinheiro(valor), 13,
                tipo == 1 ? verde : vermelho
            ));

            item.addView(texto(
                categoria == null ? "" : categoria,
                11, cinza
            ));
        }

        h.close();
    }

    class Grafico extends View {

        Paint tinta = new Paint(Paint.ANTI_ALIAS_FLAG);

        Grafico() {
            super(MainActivity.this);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            ArrayList<String> nomes = new ArrayList<>();
            ArrayList<Double> valores = new ArrayList<>();

            Cursor c = banco.getReadableDatabase().rawQuery(
                "SELECT categoria, SUM(valor) " +
                "FROM movimentacoes WHERE tipo=0 " +
                "GROUP BY categoria ORDER BY SUM(valor) DESC LIMIT 5",
                null
            );

            while (c.moveToNext()) {
                nomes.add(c.isNull(0) ? "Outros gastos" : c.getString(0));
                valores.add(c.getDouble(1));
            }
            c.close();

            float largura = getWidth();
            float altura = getHeight();

            if (nomes.size() == 0) {
                tinta.setColor(cinza);
                tinta.setTextSize(dp(13));
                canvas.drawText(
                    "Adicione despesas para visualizar o gráfico",
                    dp(8), altura / 2, tinta
                );
                return;
            }

            double maior = valores.get(0);
            if (maior <= 0) maior = 1;

            float topo = dp(12);
            float espaco = dp(39);
            float barraMax = largura - dp(125);

            for (int i = 0; i < nomes.size(); i++) {
                float y = topo + i * espaco;
                double valor = valores.get(i);

                tinta.setColor(branco);
                tinta.setTextSize(dp(11));
                canvas.drawText(
                    nomes.get(i), dp(5), y + dp(10), tinta
                );

                float inicio = dp(5);
                float larguraBarra =
                    (float) (barraMax * valor / maior);

                tinta.setColor(card);
                canvas.drawRoundRect(
                    inicio, y + dp(15),
                    inicio + barraMax, y + dp(27),
                    dp(6), dp(6), tinta
                );

                tinta.setColor(verde);
                canvas.drawRoundRect(
                    inicio, y + dp(15),
                    inicio + larguraBarra, y + dp(27),
                    dp(6), dp(6), tinta
                );

                tinta.setColor(branco);
                tinta.setTextSize(dp(10));
                canvas.drawText(
                    dinheiro(valor),
                    inicio + barraMax + dp(7),
                    y + dp(25), tinta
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
                2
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
                "data TEXT, " +
                "categoria TEXT)"
            );

            criarTabelaContas(db);
        }

        void criarTabelaContas(SQLiteDatabase db) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS contas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "descricao TEXT, " +
                "valor REAL, " +
                "vencimento TEXT, " +
                "pago INTEGER DEFAULT 0, " +
                "categoria TEXT)"
            );
        }

        @Override
        public void onUpgrade(
            SQLiteDatabase db,
            int antiga,
            int nova
        ) {
            if (antiga < 2) {
                db.execSQL(
                    "ALTER TABLE movimentacoes " +
                    "ADD COLUMN categoria TEXT DEFAULT 'Outros gastos'"
                );
                criarTabelaContas(db);
            }
        }

        void salvar(
            String descricao,
            double valor,
            int tipo,
            String categoria
        ) {
            SQLiteDatabase db = getWritableDatabase();

            ContentValues dados = new ContentValues();
            dados.put("descricao", descricao);
            dados.put("valor", valor);
            dados.put("tipo", tipo);
            dados.put("categoria", categoria);

            dados.put(
                "data",
                new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
                ).format(new Date())
            );

            db.insert("movimentacoes", null, dados);
        }

        void salvarConta(
            String descricao,
            double valor,
            String vencimento,
            String categoria
        ) {
            ContentValues dados = new ContentValues();
            dados.put("descricao", descricao);
            dados.put("valor", valor);
            dados.put("vencimento", vencimento);
            dados.put("pago", 0);
            dados.put("categoria", categoria);

            getWritableDatabase().insert(
                "contas", null, dados
            );
        }

        void pagarConta(
            int id,
            String descricao,
            double valor
        ) {
            SQLiteDatabase db = getWritableDatabase();
            db.beginTransaction();

            try {
                ContentValues movimento = new ContentValues();
                movimento.put("descricao", descricao);
                movimento.put("valor", valor);
                movimento.put("tipo", 0);
                movimento.put("categoria", "Gastos fixos mensais");
                movimento.put(
                    "data",
                    new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()
                    ).format(new Date())
                );

                db.insert(
                    "movimentacoes", null, movimento
                );

                ContentValues conta = new ContentValues();
                conta.put("pago", 1);

                db.update(
                    "contas",
                    conta,
                    "id=?",
                    new String[]{String.valueOf(id)}
                );

                db.setTransactionSuccessful();

            } finally {
                db.endTransaction();
            }
        }
    }
}
