public class ProfileManager extends Manager<Profile> {

    public ProfileManager() {
        super("profile", Profile.class);
    }

    @Override
    protected String getFileName(Profile profile) {
        return profile.getName();
    }
}
