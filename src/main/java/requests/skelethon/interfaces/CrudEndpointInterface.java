package requests.skelethon.interfaces;

import models.BaseModel;

public interface CrudEndpointInterface {
    Object post(BaseModel model);
    Object post();
    Object get(Integer id);
    Object get();
    Object put(BaseModel model);
    Object put();
    Object delete(long id);
}
