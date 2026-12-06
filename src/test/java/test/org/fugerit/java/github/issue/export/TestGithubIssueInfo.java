package test.org.fugerit.java.github.issue.export;

import java.io.IOException;
import java.util.Properties;

import org.fugerit.java.core.lang.helpers.BooleanUtils;
import org.fugerit.java.github.issue.export.GithubIssueExport;
import org.fugerit.java.github.issue.export.GithubIssueInfo;
import org.junit.Assert;
import org.junit.Test;

public class TestGithubIssueInfo {

    @Test
    public void testCache() throws IOException {
        GithubIssueInfo info = new GithubIssueInfo(new Properties());
        String issueId = "1";
        String field = "assigne";
        String value = "oneuser";
        info.addCacheEntry(issueId, field, value);
        Assert.assertEquals(value, info.getCacheEntry(issueId, field));
    }

    @Test
    public void testCalcTimeFlag() throws IOException {
        GithubIssueInfo defaultInfo = new GithubIssueInfo(new Properties());
        Assert.assertFalse(defaultInfo.isCalcTime());

        Properties trueProps = new Properties();
        trueProps.setProperty(GithubIssueExport.ARG_CALC_TIME, BooleanUtils.BOOLEAN_TRUE);
        Assert.assertTrue(new GithubIssueInfo(trueProps).isCalcTime());

        Properties falseProps = new Properties();
        falseProps.setProperty(GithubIssueExport.ARG_CALC_TIME, BooleanUtils.BOOLEAN_FALSE);
        Assert.assertFalse(new GithubIssueInfo(falseProps).isCalcTime());

        Properties shortTrueProps = new Properties();
        shortTrueProps.setProperty(GithubIssueExport.ARG_CALC_TIME_SHORT, BooleanUtils.BOOLEAN_1);
        Assert.assertTrue(new GithubIssueInfo(shortTrueProps).isCalcTime());

        Properties shortFalseProps = new Properties();
        shortFalseProps.setProperty(GithubIssueExport.ARG_CALC_TIME_SHORT, BooleanUtils.BOOLEAN_0);
        Assert.assertFalse(new GithubIssueInfo(shortFalseProps).isCalcTime());
    }

}
