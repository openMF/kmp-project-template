# legal/privacy/inventory.rb — reads app-profile/privacy.yaml (+ the identity in app.yaml) and renders
# everything a store or a regulator reads from it: the privacy policy, the Play Data safety CSV and the
# App Store privacy answers. ONE reader, used by legal/generate.sh and by the privacy-inventory
# product-health check, so the documents and the check can never parse the inventory differently.
#
# Usage (from the repo root):
#   ruby legal/privacy/inventory.rb render <repo-root> <output-dir>
require "yaml"
require "erb"
require "csv"

module PrivacyInventory
  HERE = File.expand_path(__dir__)

  # Identity values read from app.yaml, each overridable by the env var legal/generate.sh has always
  # honoured (CI can render without an app-profile edit).
  IDENTITY = {
    "APP_NAME" => %w[identity app_name],
    "APP_ID" => %w[identity app_id],
    "COMPANY_NAME" => %w[legal company_name],
    "JURISDICTION" => %w[legal jurisdiction],
    "EFFECTIVE_DATE" => %w[legal effective_date],
    "LEGAL_CONTACT_EMAIL" => %w[legal contact_email],
    "ORG_NAME" => %w[org name],
    "ORG_EMAIL" => %w[org email],
    "APP_WEBSITE" => %w[org marketing_url],
    "SUPPORT_URL" => %w[org support_url],
    "PRIVACY_POLICY_URL" => %w[org privacy_url],
  }.freeze

  # Parses a YAML file (aliases allowed: app.yaml uses anchors).
  def self.load_yaml(path)
    text = File.read(path)
    YAML.respond_to?(:unsafe_load) ? YAML.unsafe_load(text) : YAML.load(text)
  end

  # The parsed inventory plus the identity it renders with.
  class Inventory
    attr_reader :root, :data, :app, :identity

    # Loads the inventory and app.yaml under `root`; identity values honour env overrides.
    def initialize(root)
      @root = root
      @data = PrivacyInventory.load_yaml(File.join(root, "app-profile/privacy.yaml")) || {}
      app_path = File.join(root, "app-profile/app.yaml")
      @app = File.exist?(app_path) ? (PrivacyInventory.load_yaml(app_path) || {}) : {}
      @identity = IDENTITY.to_h do |env, keys|
        from_env = ENV[env].to_s
        [env, from_env.empty? ? @app.dig(*keys).to_s : from_env]
      end
      @identity["COMPANY_NAME"] = @identity["ORG_NAME"] if @identity["COMPANY_NAME"].empty?
      @identity["LEGAL_CONTACT_EMAIL"] = @identity["ORG_EMAIL"] if @identity["LEGAL_CONTACT_EMAIL"].empty?
    end

    # Every data category, as declared.
    def categories
      Array(data["categories"])
    end
    # Every service the app talks to, as declared.
    def services
      Array(data["services"])
    end
    # Categories that never leave the device.
    def device_categories
      categories.select { |c| c["storage"] == "device" }
    end
    # Categories sent to a service (what the stores call "collected").
    def sent_categories
      categories.reject { |c| c["storage"] == "device" }
    end
    # Sent categories that need the user's consent.
    def consent_categories
      sent_categories.select { |c| c["basis"] == "consent" }
    end
    # Security measures the policy may claim.
    def controls
      Array(data["security_controls"])
    end
    # True when the security control `id` is declared.
    def control?(id)
      controls.any? { |c| c["id"] == id }
    end
    # True when any category leaves the device.
    def collects_data?
      !sent_categories.empty?
    end
    # Who is responsible: address, grievance officer, DPO, representatives.
    def controller
      data["controller"] || {}
    end
    # Statements that hold for every category (no sale, no tracking, …).
    def commitments
      data["commitments"] || {}
    end
    # Youngest intended user.
    def minimum_age
      data["minimum_age"]
    end
    # Whether the app has user accounts: none, optional or required.
    def accounts
      data["accounts"].to_s
    end
    # Permissions declared for `platform` (android or ios).
    def permissions(platform)
      Array(data.dig("permissions", platform))
    end
    # The web build's relay settings.
    def web
      data["web"] || {}
    end
    # The service row with this id, or nil.
    def service(id)
      services.find { |s| s["id"] == id }
    end
    # Where privacy requests go: the grievance officer, else the legal contact.
    def contact_email
      controller.dig("grievance_officer", "email").to_s.then { |e| e.empty? ? identity["LEGAL_CONTACT_EMAIL"] : e }
    end
    # Days within which requests are answered.
    def response_days
      (data.dig("requests", "response_days") || 30).to_i
    end

    # The starting state of a consent category, from app.yaml#privacy (ABSENT = off).
    def consent_default_on?(category)
      app.dig("privacy", category["consent_setting"].to_s) == true
    end

    # Services that process data abroad under a named safeguard.
    def transfer_services
      services.select { |s| s["transfer_safeguard"] }
    end

    # The privacy policy, as Markdown.
    def render_policy
      template = File.read(File.join(HERE, "../privacy-policy/policy.md.erb"))
      ERB.new(template, trim_mode: "-").result(binding)
    end

    # The Play Console Data safety import CSV, filled in from the inventory. `skeleton` is the
    # questionnaire Play exports (every question, no answers); unknown ids raise, so a typo in the
    # inventory fails the render instead of silently dropping an answer.
    def render_play_csv(skeleton)
      rows = CSV.parse(File.read(skeleton))
      header, body = rows.first, rows.drop(1)
      body.each { |r| r[2] = nil }
      set = lambda do |qid, rid, value|
        row = body.find { |r| r[0] == qid && r[1].to_s == rid.to_s }
        raise "Play Data safety: no question #{qid} / #{rid.inspect} in #{skeleton}" unless row
        row[2] = value.to_s
      end

      set.call("PSL_DATA_COLLECTION_COLLECTS_PERSONAL_DATA", nil, collects_data?)
      set.call("PSL_SUPPORTED_ACCOUNT_CREATION_METHODS", "PSL_ACM_NONE", true) if accounts == "none"
      if collects_data?
        set.call("PSL_DATA_COLLECTION_ENCRYPTED_IN_TRANSIT", nil, control?("https"))
        set.call("PSL_SUPPORT_DATA_DELETION_BY_USER", "DATA_DELETION_YES", true)
        url = identity["PRIVACY_POLICY_URL"]
        set.call("PSL_DATA_DELETION_URL", nil, url) unless url.empty?
      end

      play_types.each do |type, use|
        group = body.find { |r| r[0].start_with?("PSL_DATA_TYPES_") && r[1] == type }
        raise "Play Data safety: unknown data type #{type}" unless group
        set.call(group[0], type, true)
        prefix = "PSL_DATA_USAGE_RESPONSES:#{type}"
        set.call("#{prefix}:PSL_DATA_USAGE_COLLECTION_AND_SHARING", "PSL_DATA_USAGE_ONLY_COLLECTED", true)
        set.call("#{prefix}:PSL_DATA_USAGE_EPHEMERAL", nil, false)
        control = use[:optional] ? "PSL_DATA_USAGE_USER_CONTROL_OPTIONAL" : "PSL_DATA_USAGE_USER_CONTROL_REQUIRED"
        set.call("#{prefix}:DATA_USAGE_USER_CONTROL", control, true)
        use[:purposes].each { |p| set.call("#{prefix}:DATA_USAGE_COLLECTION_PURPOSE", p, true) }
      end
      CSV.generate { |csv| ([header] + body).each { |r| csv << r } }
    end

    # Play data type → { purposes, optional }. A type collected by several categories takes the union
    # of their purposes, and is optional only if every one of them is.
    def play_types
      sent_categories.each_with_object({}) do |c, acc|
        Array(c.dig("play", "data_types")).each do |t|
          use = (acc[t] ||= { purposes: [], optional: true })
          use[:purposes] |= Array(c.dig("play", "purposes"))
          use[:optional] &&= c["basis"] == "consent"
        end
      end
    end

    # App Store data type → purposes, from every sent category.
    def apple_types
      sent_categories.each_with_object({}) do |c, acc|
        Array(c.dig("apple", "data_types")).each do |t|
          (acc[t] ||= []).concat(Array(c.dig("apple", "purposes"))).uniq!
        end
      end
    end

    # The Play and App Store privacy answers, as Markdown.
    def render_store_answers
      template = File.read(File.join(HERE, "store-answers.md.erb"))
      ERB.new(template, trim_mode: "-").result(binding)
    end
  end

  # Pipe-safe text for a Markdown table cell.
  def self.cell(text) = text.to_s.gsub("|", "\\|").gsub(/\s+/, " ").strip

  # Renders every output; writes them to `out_dir` when given. Returns name → text.
  def self.render_all(root, out_dir)
    inv = Inventory.new(root)
    skeleton = File.join(root, "app-profile/platforms/android/app-content/data-safety.csv")
    outputs = { "privacy-policy.md" => inv.render_policy, "store-privacy-answers.md" => inv.render_store_answers }
    outputs["play-data-safety.csv"] = inv.render_play_csv(skeleton) if File.exist?(skeleton)
    outputs.each { |name, text| File.write(File.join(out_dir, name), text) } if out_dir
    outputs
  end

  # The identity values app.yaml declares (no env overrides), for legal/_shared/config.sh — so the
  # shell side reads app-profile through this one mapping instead of a second parser.
  def self.profile_identity(root)
    path = File.join(root, "app-profile/app.yaml")
    app = File.exist?(path) ? (load_yaml(path) || {}) : {}
    IDENTITY.to_h { |env, keys| [env, app.dig(*keys).to_s.gsub(/[\t\r\n]/, " ")] }
  end
end

if $PROGRAM_NAME == __FILE__
  cmd, root, out = ARGV
  case cmd
  when "render"
    abort "usage: ruby #{$PROGRAM_NAME} render <repo-root> <output-dir>" unless root && out
    Dir.mkdir(out) unless Dir.exist?(out)
    PrivacyInventory.render_all(File.expand_path(root), out).each_key { |n| puts "  ✅ #{n}" }
  when "identity"
    abort "usage: ruby #{$PROGRAM_NAME} identity <repo-root>" unless root
    PrivacyInventory.profile_identity(File.expand_path(root)).each { |k, v| puts "#{k}\t#{v}" }
  else
    abort "usage: ruby #{$PROGRAM_NAME} render <repo-root> <output-dir> | identity <repo-root>"
  end
end
