package umonaz.omnibus.account.service;

public interface CryptoService<Salt> {

    public String encrypt( String plainText, Salt salt ); 

    public String decrypt( String cipherText );

}
