package br.senac.sp.tokensenac.controller.request;

public class TokenRequest {
    /**
     * Tempo de expiração em minutos (opcional). Se ausente, usa o padrão do app (5).
     */
    private Integer timeExpire;

    /**
     * Subject (opcional). Se ausente, usa "aluno@senac.com.br".
     */
    private String sub;

    /**
     * Scope (opcional). Se ausente, usa "acesso-aluno".
     */
    private String scope;

    public TokenRequest() {}

    public Integer getTimeExpire() {
        return timeExpire;
    }

    public void setTimeExpire(Integer timeExpire) {
        this.timeExpire = timeExpire;
    }

    public String getSub() {
        return sub;
    }

    public void setSub(String sub) {
        this.sub = sub;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

}