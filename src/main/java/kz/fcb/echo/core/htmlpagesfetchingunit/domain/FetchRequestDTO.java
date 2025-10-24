package kz.fcb.echo.core.htmlpagesfetchingunit.domain;


public class FetchRequestDTO {

    private String id;
    private String url;
    private int hash;
    private String status;
    private boolean proxyUsage;
    private boolean render;

    public FetchRequestDTO(String id,String url, boolean proxyUsage, boolean render) {
        this.id = id;
        this.url = url;
        this.proxyUsage = proxyUsage;
        this.render =render;
    }
    public FetchRequestDTO() {}


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isProxyUsage() {
        return proxyUsage;
    }

    public void setProxy(boolean proxyUsage) {
        this.proxyUsage = proxyUsage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getHash() {
        return hash;
    }

    public void setHash(int hash) {
        this.hash = hash;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public boolean isRender() {
        return render;
    }

    public void setRender(boolean render) {
        this.render = render;
    }

    @Override
    public String toString() {
        return "FetchRequestDTO{" +
                "id='" + id + '\'' +
                ", url='" + url + '\'' +
                ", hash=" + hash +
                ", status='" + status + '\'' +
                ", proxy=" + proxyUsage +
                ", render=" + render +
                '}';
    }
}
