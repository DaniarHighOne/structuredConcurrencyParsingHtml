package kz.fcb.echo.core.htmlpagesfetchingunit.domain;


public class FetchRequestDTO {

    private String id;
    private String url;
    private int hash;
    private String status;
    private boolean proxy;
    private boolean render;

    public FetchRequestDTO(String id,String url, boolean proxy, boolean render) {
        this.id = id;
        this.url = url;
        this.proxy = proxy;
        this.render =render;
    }
    public FetchRequestDTO() {}


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isProxy() {
        return proxy;
    }

    public void setProxy(boolean proxy) {
        this.proxy = proxy;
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
                ", proxy=" + proxy +
                ", render=" + render +
                '}';
    }
}
