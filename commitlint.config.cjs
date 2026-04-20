module.exports = {
  extends: ["@commitlint/config-conventional"],
  ignores: [
    (message) => message.startsWith("Merge "),
    (message) => message.startsWith("chore(release): "),
  ],
  rules: {
    "header-max-length": [2, "always", 100],
  },
};
