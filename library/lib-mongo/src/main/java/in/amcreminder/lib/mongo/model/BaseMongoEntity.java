package in.amcreminder.lib.mongo.model;

import in.amcreminder.lib.mongo.common.UserInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;

import java.util.Date;

@Getter
@Setter
@ToString
public class BaseMongoEntity {
    @Id
    private String _id;
    private Date createdAt;
    private Date updatedAt;
    private UserInfo createdByInfo;
    private UserInfo updatedByInfo;

    public String getId() {
        return _id;
    }

    public void setId(String id) {
        this._id = id;
    }
}
