package atlas.tdaq.elisa.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TestDAO {

    @Autowired
    private JdbcTemplate jdbcTemplateMsg;

    @Autowired
    private JdbcTemplate jdbcTemplateConfig;

    public String isData() {

        //log.info("logbookid is "+logbookid);
        String sql = "select logbookid from LOGBOOK_CONFIG where LOGBOOKNAME = ? ";
        //NamedParameterJdbcTemplate jdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
        //MapSqlParameterSource namedParameters = new MapSqlParameterSource("LOGBOOKID", 70);
        try {
            String logname = jdbcTemplateConfig.queryForObject(sql,String.class,"ATLAS");
                //log.info("logbook "+logname);
                return logname;
            }catch(EmptyResultDataAccessException erDAE){
                //log.error("No such logbook defined in the db.");
                throw new RuntimeException("ERROR: there is no such a logbook defined in the database.");
            }catch(DataAccessException eDAE){
                throw eDAE;
            }


    }

    public int dsVerification() {
        int id=0;
        try {
            String sql = "SELECT ENCODING FROM ATL2_METADATA WHERE ATL2_METADATA.LOGBOOK=70 AND MESS_ID= 134109 ";
            id = (int)jdbcTemplateMsg.queryForObject(sql, Integer.class);
            return id;
        }catch(EmptyResultDataAccessException erDAE){
                   //log.error(erDAE.getMessage());
                   throw erDAE;
        }catch(DataAccessException eDAE){
                   //log.error(eDAE.getMessage());
            throw eDAE;
        }catch (RuntimeException re) {
                     //   log.error("retrieve last attach_ID failed", re);
                     //   attach_id=1;
            throw re;
        }
    }

}
