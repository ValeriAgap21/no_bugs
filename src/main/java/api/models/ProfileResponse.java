package api.models;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileResponse extends BaseModel {
  private String message;
  private long id;
  private String username;
  private String password;
  private String name;
  private String role;
  private List<String> accounts;
}
