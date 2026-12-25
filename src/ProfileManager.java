public class ProfileManager extends Manager<Profile> {

    public ProfileManager() {
        super("profile", Profile.class);
    }

    @Override
    protected String dateiName(Profile profil) {
        return profil.getName();
    }
}
