package org.example.regex.token;
import org.example.regex.token.Token;
public class TokenData {
    private final Token token;
    private final String value;
    public TokenData(Token token, String value) {
        this.token = token;
        this.value = value;
    }
    public Token getToken(){
        return token;
    }
    // 获取value的值
    public String getValue(){
        return value;
    }
    @Override
    public String toString(){
        return token + "('" + value + "')";
    }
}

