package com.akashic.modern.network.syncher;

import java.util.List;

/** Dono de valores sincronizados, avisado quando eles mudam. */
public interface SyncedDataHolder {

    void onSyncedDataUpdated(EntityDataAccessor<?> key);

    /** Chamado no cliente uma vez por pacote, depois de todos os valores dele. */
    void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values);
}
