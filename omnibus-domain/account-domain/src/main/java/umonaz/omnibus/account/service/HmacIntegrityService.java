package umonaz.omnibus.account.service;

public interface HmacIntegrityService<Salt> {

    public String generateHmac( final String plainText, final Salt salt );

    public boolean verifyHmac( final String plainText, final String hmac );
}
