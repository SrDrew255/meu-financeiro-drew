
package com.drew.financeiro;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.text.method.HideReturnsTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Arrays;

public class AuthActivity extends Activity {

    private final int fundo = Color.rgb(247,246,242);
    private final int card = Color.rgb(255,255,255);
    private final int verde = Color.rgb(105,128,112);
    private final int branco = Color.rgb(48,49,46);
    private final int cinza = Color.rgb(125,125,118);

    private EditText emailCampo;
    private EditText senhaCampo;
    private EditText confirmarCampo;
    private CheckBox mostrarSenha;
    private TextView titulo;
    private TextView acaoAlternativa;
    private Button botao;

    private boolean modoCadastro = false;
    private BancoAuth banco;

    @Override
    public void onCreate(Bundle estado) {
        super.onCreate(estado);

        getWindow().setStatusBarColor(fundo);
        getWindow().setNavigationBarColor(fundo);

        SharedPreferences sessao = getSharedPreferences(
            "financeiro_auth", MODE_PRIVATE
        );

        banco = new BancoAuth();

        if(sessao.getBoolean("logado", false)) {
            abrirFinanceiro();
            return;
        }

        montarTela();
    }

    private GradientDrawable forma(int cor, int raio) {
        GradientDrawable f = new GradientDrawable();
        f.setColor(cor);
        f.setCornerRadius(raio * getResources()
            .getDisplayMetrics().density);
        return f;
    }

    private TextView texto(String valor, int tamanho, int cor) {
        TextView t = new TextView(this);
        t.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        t.setText(valor);
        t.setTextSize(tamanho);
        t.setTextColor(cor);
        return t;
    }

    private void montarTela() {
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setGravity(Gravity.CENTER);
        raiz.setPadding(28,24,28,24);
        raiz.setBackgroundColor(fundo);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout conteudo = new LinearLayout(this);
        conteudo.setOrientation(LinearLayout.VERTICAL);
        conteudo.setGravity(Gravity.CENTER_VERTICAL);
        conteudo.setPadding(8,20,8,20);

        scroll.addView(conteudo);
        raiz.addView(scroll);

        TextView logo = texto(
            "MEU FINANCEIRO DREW", 23, verde
        );
        logo.setTypeface(null, Typeface.BOLD);
        logo.setGravity(Gravity.CENTER);
        conteudo.addView(logo);

        TextView subtitulo = texto(
            "Seu controle financeiro pessoal", 13, cinza
        );
        subtitulo.setGravity(Gravity.CENTER);
        conteudo.addView(subtitulo);

        View espaco = new View(this);
        conteudo.addView(espaco,
            new LinearLayout.LayoutParams(1,45));

        LinearLayout painel = new LinearLayout(this);
        painel.setOrientation(LinearLayout.VERTICAL);
        painel.setPadding(22,24,22,24);
        painel.setBackground(forma(card,22));
        painel.setElevation(5 * getResources().getDisplayMetrics().density);
        conteudo.addView(painel);

        titulo = texto("Entrar na sua conta",22,branco);
        titulo.setTypeface(null,Typeface.BOLD);
        painel.addView(titulo);

        adicionarEspaco(painel,20);

        painel.addView(texto("E-mail",14,cinza));

        emailCampo = campo(
            "Digite seu e-mail",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );
        painel.addView(emailCampo);

        adicionarEspaco(painel,14);

        painel.addView(texto("Senha",14,cinza));

        senhaCampo = campo(
            "Digite sua senha",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        senhaCampo.setTransformationMethod(
            PasswordTransformationMethod.getInstance()
        );
        painel.addView(senhaCampo);

        mostrarSenha = new CheckBox(this);
        mostrarSenha.setText("Mostrar senha");
        mostrarSenha.setTextColor(branco);
        mostrarSenha.setButtonTintList(
            android.content.res.ColorStateList.valueOf(verde)
        );
        painel.addView(mostrarSenha);

        mostrarSenha.setOnCheckedChangeListener((b, marcado) -> {
            int posicao = senhaCampo.getSelectionStart();

            if(marcado) {
                senhaCampo.setTransformationMethod(
                    HideReturnsTransformationMethod.getInstance()
                );
            } else {
                senhaCampo.setTransformationMethod(
                    PasswordTransformationMethod.getInstance()
                );
            }

            if(posicao >= 0) {
                senhaCampo.setSelection(Math.min(
                    posicao, senhaCampo.length()
                ));
            }
        });

        confirmarCampo = campo(
            "Confirme sua senha",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
        confirmarCampo.setTransformationMethod(
            PasswordTransformationMethod.getInstance()
        );
        confirmarCampo.setVisibility(View.GONE);
        painel.addView(confirmarCampo);

        adicionarEspaco(painel,18);

        botao = new Button(this);
        botao.setText("ENTRAR");
        botao.setTextColor(Color.WHITE);
        botao.setTextSize(15);
        botao.setTypeface(null,Typeface.BOLD);
        botao.setBackground(forma(verde,14));
        painel.addView(botao);

        botao.setOnClickListener(v -> processarAcesso());

        adicionarEspaco(painel,14);

        acaoAlternativa = texto(
            "Criar minha conta",15,verde
        );
        acaoAlternativa.setGravity(Gravity.CENTER);
        painel.addView(acaoAlternativa);

        acaoAlternativa.setOnClickListener(v -> alternarModo());

        setContentView(raiz);
    }

    private EditText campo(String dica, int tipo) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(branco);
        e.setHintTextColor(cinza);
        e.setHint(dica);
        e.setInputType(tipo);
        e.setPadding(14,10,14,10);
        e.setBackground(forma(
            Color.rgb(240,239,234),12
        ));
        return e;
    }

    private void adicionarEspaco(LinearLayout l,int altura) {
        View v = new View(this);
        l.addView(v,
            new LinearLayout.LayoutParams(1,altura));
    }

    private void alternarModo() {
        modoCadastro = !modoCadastro;

        titulo.setText(
            modoCadastro ? "Criar sua conta" : "Entrar na sua conta"
        );

        botao.setText(
            modoCadastro ? "CRIAR CONTA" : "ENTRAR"
        );

        confirmarCampo.setVisibility(
            modoCadastro ? View.VISIBLE : View.GONE
        );

        acaoAlternativa.setText(
            modoCadastro ? "Já tenho uma conta" : "Criar minha conta"
        );
    }

    private void processarAcesso() {
        String email = emailCampo.getText()
            .toString().trim().toLowerCase();

        String senha = senhaCampo.getText()
            .toString();

        if(email.isEmpty() || senha.isEmpty()) {
            aviso("Preencha o e-mail e a senha.");
            return;
        }

        if(!android.util.Patterns.EMAIL_ADDRESS
            .matcher(email).matches()) {
            aviso("Digite um e-mail válido.");
            return;
        }

        if(senha.length() < 6) {
            aviso("A senha precisa ter pelo menos 6 caracteres.");
            return;
        }

        if(modoCadastro) {
            String confirmar = confirmarCampo.getText()
                .toString();

            if(!senha.equals(confirmar)) {
                aviso("As senhas não são iguais.");
                return;
            }

            if(banco.existeConta()) {
                aviso("Já existe uma conta cadastrada neste aparelho.");
                return;
            }

            if(banco.cadastrar(email,senha)) {
                entrar();
                aviso("Conta criada com sucesso!");
            } else {
                aviso("Não foi possível criar a conta.");
            }

        } else {
            if(banco.validar(email,senha)) {
                entrar();
            } else {
                aviso("E-mail ou senha incorretos.");
            }
        }
    }

    private void entrar() {
        getSharedPreferences(
            "financeiro_auth",MODE_PRIVATE
        ).edit().putBoolean("logado",true).apply();

        abrirFinanceiro();
    }

    private void abrirFinanceiro() {
        Intent intent = new Intent(
            AuthActivity.this,MainActivity.class
        );
        startActivity(intent);
        finish();
    }

    private void aviso(String mensagem) {
        Toast.makeText(
            this,mensagem,Toast.LENGTH_LONG
        ).show();
    }

    private class BancoAuth extends SQLiteOpenHelper {

        BancoAuth() {
            super(
                AuthActivity.this,
                "financeiro_auth.db",
                null,
                1
            );
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(
                "CREATE TABLE usuarios (" +
                "id INTEGER PRIMARY KEY," +
                "email TEXT UNIQUE NOT NULL," +
                "salt BLOB NOT NULL," +
                "senha_hash BLOB NOT NULL)"
            );
        }

        @Override
        public void onUpgrade(
            SQLiteDatabase db,int antiga,int nova
        ) {
        }

        boolean existeConta() {
            Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM usuarios",null
            );

            boolean existe = false;
            if(c.moveToFirst()) existe = c.getInt(0) > 0;
            c.close();
            return existe;
        }

        boolean cadastrar(String email,String senha) {
            try {
                byte[] salt = new byte[16];
                new SecureRandom().nextBytes(salt);

                byte[] hash = gerarHash(senha,salt);

                ContentValues dados = new ContentValues();
                dados.put("email",email);
                dados.put("salt",salt);
                dados.put("senha_hash",hash);

                long resultado = getWritableDatabase().insert(
                    "usuarios",null,dados
                );

                return resultado != -1;

            } catch(Exception erro) {
                return false;
            }
        }

        boolean validar(String email,String senha) {
            Cursor c = getReadableDatabase().rawQuery(
                "SELECT salt,senha_hash FROM usuarios " +
                "WHERE email=?",
                new String[]{email}
            );

            if(!c.moveToFirst()) {
                c.close();
                return false;
            }

            byte[] salt = c.getBlob(0);
            byte[] hashSalvo = c.getBlob(1);
            c.close();

            try {
                byte[] hashDigitado = gerarHash(senha,salt);
                return java.security.MessageDigest.isEqual(
                    hashSalvo,hashDigitado
                );
            } catch(Exception erro) {
                return false;
            }
        }

        private byte[] gerarHash(
            String senha,byte[] salt
        ) throws Exception {
            PBEKeySpec spec = new PBEKeySpec(
                senha.toCharArray(),salt,120000,256
            );

            try {
                SecretKeyFactory fabrica =
                    SecretKeyFactory.getInstance(
                        "PBKDF2WithHmacSHA1"
                    );

                return fabrica.generateSecret(spec)
                    .getEncoded();

            } finally {
                spec.clearPassword();
            }
        }
    }
}
