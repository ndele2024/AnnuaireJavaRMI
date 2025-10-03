package entity;

public class Response {
    private ResponseType type;
    //private int code;
    private String data;

    public Response(ResponseType type, String data) {
        this.type = type;
        this.data = data;
    }

    public Response() {
    }

    public ResponseType getType() {
        return type;
    }

    public String getTypeToString() {
        return type.toString();
    }

    public void setType(ResponseType type) {
        this.type = type;
    }

    public void setTypeFromString(String type) {
        this.type = ResponseType.valueOf(type);
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
