package io.github.trysac.spring_boot_starter_audit;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuration properties for the audit starter. */
@ConfigurationProperties(prefix = "audit")
public class AuditProperties {

  private boolean enabled = true;
  private List<String> mask = new ArrayList<>();

  /** Creates default audit properties. */
  public AuditProperties() {}

  /**
   * Returns whether auditing is enabled.
   *
   * @return whether auditing is enabled
   */
  public boolean isEnabled() {
    return enabled;
  }

  /**
   * Sets whether auditing is enabled.
   *
   * @param enabled whether auditing is enabled
   */
  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  /**
   * Returns the field names that must be masked.
   *
   * @return the masked field names
   */
  public List<String> getMask() {
    return mask;
  }

  /**
   * Sets the field names that must be masked.
   *
   * @param mask the masked field names
   */
  public void setMask(List<String> mask) {
    this.mask = mask;
  }
}
