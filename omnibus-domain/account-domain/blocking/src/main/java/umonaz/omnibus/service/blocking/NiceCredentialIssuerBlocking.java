package umonaz.omnibus.service.blocking;

import umonaz.omnibus.account.domain.credential.NiceCredential;
import umonaz.omnibus.account.domain.credential.NiceCredentialFoundation;
import umonaz.omnibus.account.domain.credential.NiceCredentialMaterial;
import umonaz.omnibus.account.domain.credential.NiceKeyMaterial;
import umonaz.omnibus.account.domain.credential.NiceSymmetricSalt;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

public interface NiceCredentialIssuerBlocking {

    NiceCredential issue();

    NiceSymmetricSalt generateSymmetricSalt(NiceKeyMaterial niceKeyMaterial);

    NiceCredentialFoundation encryptedKeyMaterial(NiceCredentialMaterial niceCredentialMaterial);

    NiceCredential generateNiceCredential(
        NiceCredentialFoundation niceCredentialFoundation,
        NiceAuthResponseBody niceAuthResponseBody
    );
}
