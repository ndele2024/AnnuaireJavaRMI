package entity;

public class Request {
    private RequestType type;
    private String data;

    public Request(RequestType type, String data) {
        this.type = type;
        this.data = data;
    }

    public Request() {
    }

    public RequestType getType() {
        return type;
    }

    public String getTypeToString() {
        return type.toString();
    }

    public void setTypeFromString(String t) {
        this.type = RequestType.valueOf(t);
    }

    public void setType(RequestType type) {
        this.type = type;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
